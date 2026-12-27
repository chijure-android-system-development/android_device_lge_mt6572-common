# Symbols the stock MTK/LG blobs expect from MTK's patched framework. Loaded into
# every process with LD_PRELOAD (init.rc): the KitKat linker always searches
# preloaded libraries, even for a blob's indirect dependencies.
LOCAL_PATH := $(call my-dir)

include $(CLEAR_VARS)
LOCAL_MODULE := libmtk_symbols
LOCAL_MODULE_TAGS := optional
LOCAL_SRC_FILES := \
    xlog.c \
    pmem.c \
    netutils.c \
    openssl_ext.c \
    mtk_audio.cpp \
    mtk_omx.cpp \
    ../../../../frameworks/av/camera/MtkCameraParameters.cpp
LOCAL_C_INCLUDES := frameworks/av/include
LOCAL_SHARED_LIBRARIES := liblog libutils libdl
include $(BUILD_SHARED_LIBRARY)
