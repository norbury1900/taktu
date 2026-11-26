Add-Type -AssemblyName System.Drawing

Add-Type -ReferencedAssemblies System.Drawing -TypeDefinition @"
using System;
using System.Collections.Generic;
using System.Drawing;
using System.Drawing.Imaging;
using System.Runtime.InteropServices;

public static class BgCut
{
    public static void Run(string src, string dst, int cx, int cy, int cw, int ch, int tol)
    {
        using (var bmp = new Bitmap(src))
        using (var crop = bmp.Clone(new Rectangle(cx, cy, cw, ch), bmp.PixelFormat))
        using (var outBmp = new Bitmap(cw, ch, PixelFormat.Format32bppArgb))
        {
            using (var g = Graphics.FromImage(outBmp)) g.DrawImage(crop, 0, 0, cw, ch);

            var rect = new Rectangle(0, 0, cw, ch);
            var data = outBmp.LockBits(rect, ImageLockMode.ReadWrite, PixelFormat.Format32bppArgb);
            int stride = data.Stride;
            byte[] px = new byte[stride * ch];
            Marshal.Copy(data.Scan0, px, 0, px.Length);

            // 参考色：取四角平均
            Func<int, int, long> rgbAt = (x, y) => {
                int i = y * stride + x * 4;
                return (px[i + 2] << 16) | (px[i + 1] << 8) | px[i];
            };
            long sumR = 0, sumG = 0, sumB = 0;
            int[] xs = { 0, cw - 1, 0, cw - 1 }, ys = { 0, 0, ch - 1, ch - 1 };
            for (int k = 0; k < 4; k++) {
                long c = rgbAt(xs[k], ys[k]);
                sumR += (c >> 16) & 0xFF; sumG += (c >> 8) & 0xFF; sumB += c & 0xFF;
            }
            double refR = sumR / 4.0, refG = sumG / 4.0, refB = sumB / 4.0;

            Func<int, bool> isBg = (i) => {
                double dr = px[i + 2] - refR, dg = px[i + 1] - refG, db = px[i] - refB;
                return (dr * dr + dg * dg + db * db) <= tol * tol;
            };

            bool[] visited = new bool[cw * ch];
            var q = new Queue<int>();
            for (int x = 0; x < cw; x++) { q.Enqueue(x); q.Enqueue((ch - 1) * cw + x); }
            for (int y = 0; y < ch; y++) { q.Enqueue(y * cw); q.Enqueue(y * cw + cw - 1); }

            while (q.Count > 0) {
                int p = q.Dequeue();
                if (visited[p]) continue;
                visited[p] = true;
                int i = (p / cw) * stride + (p % cw) * 4;
                if (!isBg(i)) continue;
                px[i + 3] = 0;
                int x = p % cw, y = p / cw;
                if (x > 0 && !visited[p - 1]) q.Enqueue(p - 1);
                if (x < cw - 1 && !visited[p + 1]) q.Enqueue(p + 1);
                if (y > 0 && !visited[p - cw]) q.Enqueue(p - cw);
                if (y < ch - 1 && !visited[p + cw]) q.Enqueue(p + cw);
            }

            Marshal.Copy(px, 0, data.Scan0, px.Length);
            outBmp.UnlockBits(data);
            outBmp.Save(dst, ImageFormat.Png);
        }
    }
}
"@

[BgCut]::Run($args[0], $args[1], [int]$args[2], [int]$args[3], [int]$args[4], [int]$args[5], [int]$args[6])
Write-Output "done"
