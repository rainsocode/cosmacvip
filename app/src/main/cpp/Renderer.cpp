/*
 * Copyright (C) 2019 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

#include <jni.h>
#include <android/native_window.h>
#include <android/native_window_jni.h>
#include <string.h>

static ANativeWindow* pWindow;
static int palette[256][4*8];
static int gray1[4];

extern "C" {

    JNIEXPORT void JNICALL
    Java_lessons_cosmacvip_VipView_rendererinitialize(
            JNIEnv * env,
            jobject /* this */,
            jobject surface) {

        pWindow = ANativeWindow_fromSurface(env, surface);
        ANativeWindow_setBuffersGeometry(pWindow, 4*64 +2, 2*128 +2, WINDOW_FORMAT_RGBA_8888);
            // ditherを減らすために水平方向を4*、垂直方向を2*している

        // palette[byte]に、byteに対応した画素のならびを設定する
        for (int i=0; i<256; i++) {
            for (int j=0; j<8; j++) {
                if ((i<<j)&0x80)  for (int k=0; k<4; k++)  palette[i][j*4+k] = 0xFFFFF0D0;
                else  for (int k=0; k<4; k++)  palette[i][j*4+k] = 0xFF404040;
            }
        }
        for (int k=0; k<4; k++)  gray1[k] = 0xFF404040;
    }

    JNIEXPORT void JNICALL
    Java_lessons_cosmacvip_VipView_render(
            JNIEnv * env,
            jobject /* this */,
            jbyteArray pixels) {
        ANativeWindow_Buffer buffer;
        jbyte* pixel8 = (*env).GetByteArrayElements(pixels, 0);

        if (ANativeWindow_lock(pWindow, &buffer, NULL) == 0) {
            int* pixel1 = (int*)(buffer.bits);

            memcpy(pixel1++, gray1, 4);
            for (int j=0; j<8; j++) {
                memcpy(pixel1, palette[0], 4*4*8);
                pixel1 += 4*8;
            }
            memcpy(pixel1++, gray1, 4);
            pixel1 += buffer.stride - buffer.width;

            for (int i=0; i<128; i++) {
                int* pixelkeep = pixel1;
                memcpy(pixel1++, gray1, 4);
                for (int j=0; j<8; j++) {
                    memcpy(pixel1, palette[(unsigned char) *pixel8], 4*4*8);
                    pixel1 += 4*8;
                    pixel8++;
                }
                memcpy(pixel1++, gray1, 4);
                pixel1 += buffer.stride - buffer.width;
                // 行をコピー
                memcpy(pixel1, pixelkeep, buffer.width*4);
                pixel1 += buffer.stride;
            }

            memcpy(pixel1++, gray1, 4);
            for (int j=0; j<8; j++) {
                memcpy(pixel1, palette[0], 4*4*8);
                pixel1 += 4*8;
            }
            memcpy(pixel1++, gray1, 4);
            pixel1 += buffer.stride - buffer.width;

            ANativeWindow_unlockAndPost(pWindow);
        }
    }

    JNIEXPORT void JNICALL
    Java_lessons_cosmacvip_VipView_rendererfinalize(
            JNIEnv * env,
            jobject /* this */) {
        ANativeWindow_release(pWindow);
    }

}
