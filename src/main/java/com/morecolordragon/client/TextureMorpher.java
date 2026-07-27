package com.morecolordragon.client;

import net.minecraft.client.texture.NativeImage;

/**
 * Выполняет пространственный морфинг текстур (Spatial Morphing).
 * Использует алгоритм на основе диаграммы Вороного (BFS Distance Transform)
 * для безопасного заполнения разрывов и сдвигов UV-развертки без перемешивания островков чешуи.
 */
public class TextureMorpher {

    public static NativeImage morph(NativeImage sourceImage, NativeImage targetMask) {
        int w = targetMask.getWidth();
        int h = targetMask.getHeight();
        int sw = sourceImage.getWidth();
        int sh = sourceImage.getHeight();
        
        NativeImage result = new NativeImage(targetMask.getFormat(), w, h, false);
        
        int size = sw * sh;
        int[] nearestColor = new int[size];
        boolean[] visited = new boolean[size];
        
        int[] qX = new int[size];
        int[] qY = new int[size];
        int head = 0;
        int tail = 0;
        
        // 1. Собираем все непрозрачные пиксели исходной текстуры (Огненного дракона)
        for (int y = 0; y < sh; y++) {
            for (int x = 0; x < sw; x++) {
                int color = sourceImage.getColor(x, y);
                if (((color >> 24) & 0xFF) > 0) {
                    int idx = y * sw + x;
                    nearestColor[idx] = color;
                    visited[idx] = true;
                    qX[tail] = x;
                    qY[tail] = y;
                    tail++;
                }
            }
        }

        // Если исходник пустой, возвращаем пустую картинку
        if (tail == 0) {
            return result;
        }
        
        // 2. Распространяем цвета во все стороны (Алгоритм Вороного / BFS)
        // Ограничиваем распространение 30 пикселями (хватит с головой для исправления UV-щелей)
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}, {-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
        int maxDist = 30; 
        
        int currentDepth = 0;
        int nodesInCurrentLayer = tail;
        
        while (head < tail && currentDepth < maxDist) {
            int cx = qX[head];
            int cy = qY[head];
            int cColor = nearestColor[cy * sw + cx];
            head++;
            
            for (int[] dir : dirs) {
                int nx = cx + dir[0];
                int ny = cy + dir[1];
                if (nx >= 0 && nx < sw && ny >= 0 && ny < sh) {
                    int nIdx = ny * sw + nx;
                    if (!visited[nIdx]) {
                        visited[nIdx] = true;
                        nearestColor[nIdx] = cColor; // Передаем цвет ближайшего пикселя
                        qX[tail] = nx;
                        qY[tail] = ny;
                        tail++;
                    }
                }
            }
            
            nodesInCurrentLayer--;
            if (nodesInCurrentLayer == 0) {
                currentDepth++;
                nodesInCurrentLayer = tail - head;
            }
        }
        
        // 3. Вырезаем маску (Ледяной дракон) из залитого цветами пространства
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int tColor = targetMask.getColor(x, y);
                int tAlpha = (tColor >> 24) & 0xFF;
                
                if (tAlpha > 0) {
                    int sColor = 0;
                    if (x < sw && y < sh) {
                        int idx = y * sw + x;
                        if (visited[idx]) {
                            sColor = nearestColor[idx];
                        }
                    }
                    // Сохраняем исходный RGB огненного дракона, но берем Alpha от ледяного
                    int combinedColor = (sColor & 0x00FFFFFF) | (tAlpha << 24);
                    result.setColor(x, y, combinedColor);
                } else {
                    result.setColor(x, y, 0); // Прозрачный фон
                }
            }
        }
        
        return result;
    }
}
