# BoardConfigCommon.mk — shared board config for MT6572 LG boards
# (luv50ss / luv20ss). Verified identical between those two devices:
# partition table (dumchar_info), CPU, kernel load addresses, EGL/Mali,
# connectivity stack, RIL glue, sepolicy. Each device's own BoardConfig.mk
# includes this file first, then overrides only what genuinely differs
# (TARGET_BOOTLOADER_BOARD_NAME, TARGET_PREBUILT_KERNEL, TW/OTA device
# strings, screen size — set in cm.mk, not here).

# SoC / CPU
TARGET_BOARD_PLATFORM := mt6572
TARGET_NO_BOOTLOADER := true

TARGET_ARCH := arm
TARGET_ARCH_VARIANT := armv7-a-neon
TARGET_CPU_ABI := armeabi-v7a
TARGET_CPU_ABI2 := armeabi
# MT6572: Cortex-A7 (CPU part 0xc07) with NEON and VFPv4. The cortex-a9 bionic
# memcpy does unaligned NEON lane stores that SIGBUS in the MTK speech path.
TARGET_CPU_VARIANT := cortex-a7
TARGET_CPU_SMP := true

ARCH_ARM_HAVE_NEON := true
ARCH_ARM_HAVE_VFP := true
ARCH_ARM_HAVE_TLS_REGISTER := true

# Kernel (TARGET_PREBUILT_KERNEL path is device-specific, set after include)
TARGET_KMODULES := true

# androidboot.selinux=permissive: este kernel LG KK con SELinux falla al
# abrir /sepolicy en el arranque normal (SELinux: Could not open sepolicy:
# No such file or directory -> init reboot a recovery), aunque el archivo
# sí está presente en el ramdisk (confirmado 2026-12-21 en luv20ss).
# Mismo síntoma que bloqueó el TWRP propio del L50 (ver
# device/lge/mt6572-common/ y memoria d213-twrp-build-fail). El fix ahí fue
# compilar sepolicy + permissive temprano; aquí el fallo ocurre antes de que
# init.rc corra, así que hay que forzarlo por cmdline.
BOARD_KERNEL_CMDLINE := androidboot.hardware=mt6572 androidboot.selinux=permissive
BOARD_KERNEL_BASE := 0x10000000
BOARD_KERNEL_PAGESIZE := 2048
BOARD_MKBOOTIMG_ARGS := --ramdisk_offset 0x01000000 --tags_offset 0x00000100

# MTK boot image — shared host tool (device/lge/mt6572-common/mtkbootimg),
# shared boot.img/recovery.img make rules (device/lge/mt6572-common/bootimg.mk)
BOARD_CUSTOM_BOOTIMG := true
BOARD_CUSTOM_MKBOOTIMG := $(HOST_OUT_EXECUTABLES)/mtkbootimg$(HOST_EXECUTABLE_SUFFIX)
BOARD_CUSTOM_BOOTIMG_MK := device/lge/mt6572-common/bootimg.mk

# Partitions — confirmed identical dumchar_info layout on both the live L50
# (D213) and L20 (D100) units: same eMMC, same partition table generator.
BOARD_BOOTIMAGE_PARTITION_SIZE := 10485760
BOARD_RECOVERYIMAGE_PARTITION_SIZE := 10485760
BOARD_SYSTEMIMAGE_PARTITION_SIZE := 1572864000
BOARD_USERDATAIMAGE_PARTITION_SIZE := 1677721600
BOARD_FLASH_BLOCK_SIZE := 131072

TARGET_USERIMAGES_USE_EXT4 := true
TARGET_USERIMAGES_SPARSE_EXT_DISABLED := false

# EGL
BOARD_EGL_CFG := device/lge/mt6572-common/rootdir/configs/egl.cfg
USE_OPENGL_RENDERER := true
BOARD_EGL_WORKAROUND_BUG_10194508 := true

# Display
COMMON_GLOBAL_CFLAGS += -DDISABLE_HW_ID_MATCH_CHECK

# Bluetooth
BOARD_HAVE_BLUETOOTH := true
BOARD_HAVE_BLUETOOTH_MTK := true
BOARD_BLUETOOTH_DOES_NOT_USE_RFKILL := true
BOARD_BLUETOOTH_BDROID_BUILDCFG_INCLUDE_DIR := device/lge/mt6572-common/bluetooth

# WiFi
BOARD_CONNECTIVITY_VENDOR := MediaTek
BOARD_CONNECTIVITY_MODULE := conn_soc
WPA_SUPPLICANT_VERSION := VER_0_8_X
BOARD_HOSTAPD_DRIVER := NL80211
BOARD_HOSTAPD_PRIVATE_LIB := lib_driver_cmd_mt66xx
BOARD_WPA_SUPPLICANT_DRIVER := NL80211
BOARD_WPA_SUPPLICANT_PRIVATE_LIB := lib_driver_cmd_mt66xx
WIFI_DRIVER_FW_PATH_PARAM := "/dev/wmtWifi"
WIFI_DRIVER_FW_PATH_STA := STA
WIFI_DRIVER_FW_PATH_AP := AP
WIFI_DRIVER_FW_PATH_P2P := P2P

# RIL
BOARD_RIL_CLASS := ../../../device/lge/mt6572-common/ril/

# Power
TARGET_POWERHAL_VARIANT := cm

# SELinux — confirmed byte-identical between luv50ss and luv20ss
BOARD_SEPOLICY_DIRS := \
    device/lge/mt6572-common/sepolicy

BOARD_SEPOLICY_UNION := \
    device.te \
    app.te \
    system.te \
    file_contexts

# Recovery — same fstab on both devices (same dumchar_info partition table)
TARGET_RECOVERY_FSTAB := device/lge/mt6572-common/rootdir/fstab.mt6572
BOARD_HAS_NO_SELECT_BUTTON := true
# Intentional: recovery is TWRP (built separately) and "reboot recovery"
# uses the kernel reboot reason.
BOARD_HAS_NO_MISC_PARTITION := true
TARGET_RECOVERY_PIXEL_FORMAT := "RGBA_8888"
TARGET_USE_CUSTOM_LUN_FILE_PATH := /sys/devices/virtual/android_usb/android0/f_mass_storage/lun/file
BOARD_HAS_LARGE_FILESYSTEM := true
BOARD_VOLD_MAX_PARTITIONS := 30
BOARD_SUPPRESS_SECURE_ERASE := true
BOARD_SUPPRESS_EMMC_WIPE := true
BOARD_USES_MMCUTILS := true

# Deodex
WITH_DEXPREOPT := false
DISABLE_DEXPREOPT := true

# MTK camera HAL: CameraClient unwraps MTK JPEG/shutter messages (MTK_HARDWARE
# in libcameraservice) and CameraSource maps the yuv420i recording format.
TARGET_MTK_CAMERA_PARAMETERS := true

# FM radio on the loudspeaker (see hardware/libhardware_legacy/audio)
BOARD_HAS_MTK_FM := true

# CMHW (TapToWake -> knockd)
BOARD_HARDWARE_CLASS := device/lge/mt6572-common/cmhw/

# MTK audio HAL records only at 48 kHz stereo: AudioFlinger resamples.
# Confirmed needed on luv50ss; assumed true on luv20ss too (same audio HAL
# blob family) until build-tested otherwise.
TARGET_MTK_AUDIO_INPUT_ANY_RATE := true
