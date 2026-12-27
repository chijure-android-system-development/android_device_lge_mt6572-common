# mt6572-common (cm-11.0)

Platform tree shared by the LG MT6572 ports (L20 D100 `luv20ss`, L50 D213 `luv50ss`):
RIL, audio, Bluetooth, knockON, sepolicy, boot image tool and FM radio app.

## Framework patches

From the root of the LineageOS cm-11.0 tree:

```bash
P=$PWD/device/lge/mt6572-common/patches
git -C frameworks/av apply $P/frameworks_av.patch
git -C frameworks/base apply $P/frameworks_base.patch
git -C hardware/libhardware_legacy apply $P/hardware_libhardware_legacy.patch
git -C packages/apps/Camera2 apply $P/packages_apps_Camera2.patch
```

Generated against these LineageOS commits:

| Project | Commit |
|---|---|
| frameworks/av | 17f78687c77a7bb724ea838aaaf5925689dee126 |
| frameworks/base | 16b778a002b776cdb5d097d2566732ad02ee0773 |
| hardware/libhardware_legacy | 1cd20a0bfb5e409f431850929996941a14ed0ffa |
| packages/apps/Camera2 | 8eb57c10e31e5b5616cb82ed03b1d45960197870 |
