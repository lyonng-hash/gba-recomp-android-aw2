#include <jni.h>
#include <android/log.h>
#include <GLES2/gl2.h>

#define LOG_TAG "GbaRecompJNI"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

extern "C" {

JNIEXPORT void JNICALL
Java_com_omarchy_gbarecomp_GbaMainActivity_nativeSendKey(JNIEnv *env, jobject thiz, jint gba_key, jboolean is_down) {
    LOGI("GBA Key event: key=%d, down=%d", (int)gba_key, (int)is_down);
}

JNIEXPORT void JNICALL
Java_com_omarchy_gbarecomp_GbaMainActivity_nativeSendAxis(JNIEnv *env, jobject thiz, jfloat x, jfloat y, jfloat hat_x, jfloat hat_y) {
    // Handle joystick/hat movement for 240x240 precise input
}

}
