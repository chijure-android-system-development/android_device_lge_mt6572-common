#!/system/bin/sh
# MTK modules register these char devices without a device class, so ueventd
# never sees them; CM11 init has no mknod builtin.
BB=/system/xbin/busybox

mk() { # node major minor mode owner group
    [ -e /dev/$1 ] || $BB mknod /dev/$1 c $2 $3
    chmod $4 /dev/$1
    chown $5:$6 /dev/$1
}

mk Vcodec 160 0 0660 system media
mk sec    182 0 0660 root   system
mk fm     193 0 0660 system media
mk devmap 196 0 0440 root   system
mk ampc0  151 0 0660 bluetooth bluetooth
