#!/system/bin/sh
# wmt_loader loads mtk_fm_drv late in boot and leaves /dev/fm as root 0600.
# The radio app runs as system, so hand the node over once the driver is up.
i=0
while [ $i -lt 30 ]; do
    if [ -d /sys/module/mtk_fm_drv ] && [ -c /dev/fm ]; then
        chown system.media /dev/fm
        chmod 0660 /dev/fm
    fi
    sleep 2
    i=$((i+1))
done
