LOCAL_PATH := $(call my-dir)

include $(CLEAR_VARS)
LOCAL_MODULE := knockd
LOCAL_MODULE_TAGS := optional
LOCAL_SRC_FILES := knockd.c
LOCAL_SHARED_LIBRARIES := libcutils liblog
include $(BUILD_EXECUTABLE)
