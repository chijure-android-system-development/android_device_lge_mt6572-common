# AOSP legacy audio policy plus the volume hints the MTK audio HAL needs.
# audio_policy.<ro.hardware> is preferred over audio_policy.default.
LOCAL_PATH := $(call my-dir)

include $(CLEAR_VARS)
LOCAL_MODULE := audio_policy.mt6572
LOCAL_MODULE_PATH := $(TARGET_OUT_SHARED_LIBRARIES)/hw
LOCAL_MODULE_TAGS := optional
LOCAL_SRC_FILES := AudioPolicyManagerMtk.cpp
LOCAL_SHARED_LIBRARIES := libcutils libutils liblog
LOCAL_STATIC_LIBRARIES := libmedia_helper
LOCAL_WHOLE_STATIC_LIBRARIES := libaudiopolicy_legacy
include $(BUILD_SHARED_LIBRARY)
