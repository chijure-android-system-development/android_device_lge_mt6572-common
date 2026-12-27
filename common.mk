# common.mk — shared product definition for MT6572 LG boards
# (luv50ss / luv20ss). Each device's device.mk inherits this after its own
# vendor-blobs inherit, then only adds its kernel PRODUCT_COPY_FILES rule
# and PRODUCT_NAME/PRODUCT_DEVICE.

$(call inherit-product, $(SRC_TARGET_DIR)/product/languages_full.mk)

DEVICE_PACKAGE_OVERLAYS += device/lge/mt6572-common/overlay

COMMON_PATH := device/lge/mt6572-common

# Packages
# MTK symbols for the stock blobs, loaded with LD_PRELOAD (init.rc)
PRODUCT_PACKAGES += \
    libmtk_symbols

PRODUCT_PACKAGES += \
    lights.mt6572

PRODUCT_PACKAGES += \
    audio.r_submix.default \
    audio.a2dp.default \
    audio.usb.default \
    audio.primary.mt6572 \
    audio_policy.mt6572

# FM radio app on top of the stock libfmjni.so
PRODUCT_PACKAGES += \
    MtkFmRadio

PRODUCT_PACKAGES += \
    lib_driver_cmd_mt66xx

# Ramdisk
PRODUCT_COPY_FILES += \
    $(COMMON_PATH)/rootdir/fstab.mt6572:root/fstab.mt6572 \
    $(COMMON_PATH)/rootdir/init.rc:root/init.rc \
    $(COMMON_PATH)/rootdir/init.mt6572.rc:root/init.mt6572.rc \
    $(COMMON_PATH)/rootdir/init.mt6572.usb.rc:root/init.mt6572.usb.rc \
    $(COMMON_PATH)/rootdir/init.recovery.mt6572.rc:root/init.recovery.mt6572.rc \
    $(COMMON_PATH)/rootdir/init.project.rc:root/init.project.rc \
    $(COMMON_PATH)/rootdir/init.modem.rc:root/init.modem.rc \
    $(COMMON_PATH)/rootdir/init.xlog.rc:root/init.xlog.rc \
    $(COMMON_PATH)/rootdir/init.fuse.rc:root/init.fuse.rc \
    $(COMMON_PATH)/rootdir/ueventd.mt6572.rc:root/ueventd.mt6572.rc

# Keylayout
PRODUCT_COPY_FILES += \
    $(COMMON_PATH)/rootdir/configs/mtk-kpd.kl:system/usr/keylayout/mtk-kpd.kl \
    $(COMMON_PATH)/rootdir/configs/mtk-tpd.kl:system/usr/keylayout/mtk-tpd.kl \
    $(COMMON_PATH)/rootdir/configs/ACCDET.kl:system/usr/keylayout/ACCDET.kl

# Media
PRODUCT_COPY_FILES += \
    $(COMMON_PATH)/rootdir/configs/media_codecs.xml:system/etc/media_codecs.xml \
    $(COMMON_PATH)/rootdir/configs/media_profiles.xml:system/etc/media_profiles.xml

# BT stack needs nvram group
PRODUCT_COPY_FILES += \
    $(COMMON_PATH)/rootdir/configs/permissions/com.mediatek.bt_nvram.xml:system/etc/permissions/com.mediatek.bt_nvram.xml

# Flashlight: only luv50ss has LED flash hardware, so Torch is added in that
# device's own device.mk instead of here (luv20ss has no LED to drive).

# LG KnockON (double tap to wake)
PRODUCT_PACKAGES += \
    knockd
PRODUCT_COPY_FILES += \
    $(COMMON_PATH)/knockd/knock_on.kl:system/usr/keylayout/knock_on.kl

# MTK char device nodes
PRODUCT_COPY_FILES += \
    $(COMMON_PATH)/rootdir/init.adbd_reset.sh:system/etc/init.adbd_reset.sh \
    $(COMMON_PATH)/rootdir/init.mtk_nodes.sh:system/etc/init.mtk_nodes.sh \
    $(COMMON_PATH)/rootdir/init.mtk_fm.sh:system/etc/init.mtk_fm.sh

# WiFi
PRODUCT_COPY_FILES += \
    $(COMMON_PATH)/rootdir/configs/wifi/wpa_supplicant.conf:system/etc/wifi/wpa_supplicant.conf \
    $(COMMON_PATH)/rootdir/configs/wifi/wpa_supplicant_overlay.conf:system/etc/wifi/wpa_supplicant_overlay.conf

# Audio policy
PRODUCT_COPY_FILES += \
    $(COMMON_PATH)/rootdir/configs/audio_policy.conf:system/etc/audio_policy.conf

# Permissions
PRODUCT_COPY_FILES += \
    frameworks/native/data/etc/handheld_core_hardware.xml:system/etc/permissions/handheld_core_hardware.xml \
    frameworks/native/data/etc/android.hardware.wifi.xml:system/etc/permissions/android.hardware.wifi.xml \
    frameworks/native/data/etc/android.hardware.bluetooth_le.xml:system/etc/permissions/android.hardware.bluetooth_le.xml \
    frameworks/native/data/etc/android.hardware.bluetooth.xml:system/etc/permissions/android.hardware.bluetooth.xml \
    frameworks/native/data/etc/android.hardware.touchscreen.multitouch.jazzhand.xml:system/etc/permissions/android.hardware.touchscreen.multitouch.jazzhand.xml \
    frameworks/native/data/etc/android.hardware.telephony.gsm.xml:system/etc/permissions/android.hardware.telephony.gsm.xml \
    frameworks/native/data/etc/android.hardware.sensor.accelerometer.xml:system/etc/permissions/android.hardware.sensor.accelerometer.xml \
    frameworks/native/data/etc/android.hardware.sensor.compass.xml:system/etc/permissions/android.hardware.sensor.compass.xml \
    frameworks/native/data/etc/android.hardware.sensor.proximity.xml:system/etc/permissions/android.hardware.sensor.proximity.xml \
    frameworks/native/data/etc/android.hardware.location.gps.xml:system/etc/permissions/android.hardware.location.gps.xml \
    frameworks/native/data/etc/android.hardware.camera.flash-autofocus.xml:system/etc/permissions/android.hardware.camera.flash-autofocus.xml

# SELinux policy is built from BOARD_SEPOLICY_DIRS in BoardConfig.mk

# System properties
PRODUCT_PROPERTY_OVERRIDES += \
    ro.mediatek.version.release=ALPS.W10.24.p0 \
    ro.mediatek.platform=MT6572 \
    ro.mediatek.chip_ver=S01 \
    ro.mediatek.version.branch=KK.AOSP \
    ro.mediatek.version.sdk=1 \
    ro.telephony.sim.count=1 \
    ro.mount.fs=EXT4 \
    persist.mtk.wcn.combo.chipid=-1

# MTP by default; debuggable builds get ",adb" appended by post_process_props.
PRODUCT_DEFAULT_PROPERTY_OVERRIDES += \
    persist.sys.usb.config=mtp

$(call inherit-product, build/target/product/full.mk)

# Dalvik heap config for 512MB RAM
$(call inherit-product, frameworks/native/build/phone-hdpi-512-dalvik-heap.mk)
