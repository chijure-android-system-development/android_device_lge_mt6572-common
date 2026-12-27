LOCAL_PATH := $(call my-dir)

# Shared platform tree for MT6572 LG boards (luv50ss / luv20ss and any
# future sibling with the same stock MTK/LG build family). Built whenever
# one of those is the lunch target, same pattern as a *-common device tree.
ifneq ($(filter $(TARGET_DEVICE),luv50ss luv20ss),)
include $(call all-makefiles-under,$(LOCAL_PATH))
endif
