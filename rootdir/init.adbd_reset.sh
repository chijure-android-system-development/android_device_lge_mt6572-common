#!/system/bin/sh
# Restart adbd with a full USB re-enumeration.
# The MTK f_adb gadget gets stuck if adbd is restarted while the link stays up
# (init's "restart" is asynchronous, so "enable 0; restart adbd; enable 1" brings
# USB back before the old adbd is gone). Do it in order and wait for each step.
setprop ctl.stop adbd
i=0
while [ -n "$(pidof adbd)" ] && [ $i -lt 50 ]; do
    sleep 0.1
    i=$((i + 1))
done
echo 0 > /sys/class/android_usb/android0/enable
sleep 0.5
echo 1 > /sys/class/android_usb/android0/enable
setprop ctl.start adbd
