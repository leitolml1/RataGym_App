#include "workout.h"
#include <jni.h>
#include <stdlib.h>

JNIEXPORT jbyteArray JNICALL Java_com_ratagym_app_Engine_apply(
        JNIEnv *env, jclass cls, jbyteArray request) {
    (void)cls;
    jsize n = (*env)->GetArrayLength(env, request);
    if (n <= 0 || n > 1024 * 1024) return NULL;
    // One action can add at most one entry to the input state.
    size_t capacity = (size_t)n * 2 + 1024;
    uint8_t *buf = malloc(capacity);
    if (!buf) return NULL;
    jbyte *src = (*env)->GetByteArrayElements(env, request, NULL);
    if (!src) { free(buf); return NULL; }
    uint64_t size = workout_apply((uint8_t *)src, n, buf, capacity);
    (*env)->ReleaseByteArrayElements(env, request, src, JNI_ABORT);
    jbyteArray result = NULL;
    if (size && size <= capacity) {
        result = (*env)->NewByteArray(env, (jsize)size);
        if (result) (*env)->SetByteArrayRegion(env, result, 0, (jsize)size, (jbyte *)buf);
    }
    free(buf);
    return result;
}
