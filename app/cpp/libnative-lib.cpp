#include <Jni.h>
#include <string>
#include <android/log.h>
#include <math.h>

std::string getData(int x){
    std::string app_secret = "Null";

    if (x == 1) app_secret = "123456789";
    if (x == 2) app_secret = "abcdefgh";
    if (x == 3) app_secret = "ABCDEFGH";

    return app_secret;
}

//JNIEXPORT what is .so file and what is .library
//JNICALL ist is also a macro it ensure jvm correctly call it.
// it is called thread or function
extern "C" jstring
Java_com_arun_demo_MainActivity_getApiKey(
        JNIEnv *env,
        jobject /* this */,
        jint id
        ){
    std::string app_secret = "Null";
    app_secret = getData(id);
    return env->NewStringUTF(app_secret.c_str());
}

extern "C" jint
Java_com_arun_demo_MainActivity_sumFromJni(
        JNIEnv *env,
        jobject /* this */,
        jint a,
        jint b
){
    __android_log_print(ANDROID_LOG_ERROR,"TAG","sumFromJni - error");
    __android_log_print(ANDROID_LOG_DEBUG,"TAG","sumFromJni - debug");
    jint result = sqrt(25);
    __android_log_print(ANDROID_LOG_VERBOSE,"TAG","sumFromJni - verbose");
    __android_log_print(ANDROID_LOG_WARN,"TAG","sumFromJni - warn");
    __android_log_print(ANDROID_LOG_INFO,"TAG","sumFromJni - info %d", result);

    return a+b;
}

extern "C" JNIEXPORT void JNICALL
Java_com_arun_demo_MainActivity_calculateSum(
        JNIEnv *env,
        jobject /* this */,
        jint a,
        jint b
){
    jint result =  a+b;
    jclass activityClass = env->GetObjectClass(gOnSumCalculatedListener);
    jmethodID methodID = env->GetMethodID(activityClass, "onSumCalculated", "(I)V");
    env->CallVoidMethod(gOnSumCalculatedListener, methodID, result);


}
static jobject gOnSumCalculatedListener = nullptr;

extern "C" JNIEXPORT void JNICALL
Java_com_arun_demo_MainActivity_initializeNative(
        JNIEnv* env,
        jobject instance,
      ) {

    gOnSumCalculatedListener = env->NewGlobalRef(instance);



}
extern "C" JNIEXPORT jintArray JNICALL
Java_com_arun_demo_MainActivity_convertToGrayscale(
        JNIEnv* env,
        jobject /* this */,
        jintArray pixels,
        jint width,
        jint height) {

    jint *pixelsData = env->GetIntArrayElements(pixels, NULL);

    for(int i=0; i<width * height; i++) {
        jint alpha = (pixelsData[i] & 0xFF000000);
        jint red = (pixelsData[i] & 0x00FF0000) >> 16;
        jint green = (pixelsData[i] & 0x0000FF00) >> 8;
        jint blue = (pixelsData[i] & 0x000000FF);

        //Luminosity method decreases the contribution of red color
        // and increases the contribution of green color, and put blue color
        // contribution in between these two.
        //jint gray = (red + green + blue) / 3;

        // Convert to grayscale using luminosity method
        jint gray = (red * 0.21 + green * 0.72 + blue * 0.07);
        gray = alpha | (gray << 16) | (gray << 8) | gray;

        pixelsData[i] = gray;
    }

    jintArray results = env->NewIntArray(width * height);
    env->SetIntArrayRegion(results, 0, width * height, pixelsData);

    env->ReleaseIntArrayElements(pixels, pixelsData, 0);
    return results;
}
