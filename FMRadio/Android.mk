LOCAL_PATH := $(call my-dir)
include $(CLEAR_VARS)

LOCAL_MODULE_TAGS := optional
LOCAL_SRC_FILES := $(call all-java-files-under, src)
LOCAL_PACKAGE_NAME := MtkFmRadio
# /dev/fm is 0660 system:media, so the app runs as the system uid
LOCAL_CERTIFICATE := platform
LOCAL_PRIVILEGED_MODULE := true
# libfmjni.so registers its methods by class and method name
LOCAL_PROGUARD_ENABLED := disabled

include $(BUILD_PACKAGE)
