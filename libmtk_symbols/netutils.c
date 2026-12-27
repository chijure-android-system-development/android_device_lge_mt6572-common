/*
 * MTK libnetutils extension used by /system/bin/thermal (WMT thermal repeater)
 * to throttle WiFi tethering when the device is hot. AOSP libnetutils lacks it;
 * reporting success keeps the daemon alive, it only loses the tethering limit.
 */
int ifc_set_throttle(const char *ifname, int rxKbps, int txKbps)
{
    (void)ifname;
    (void)rxKbps;
    (void)txKbps;
    return 0;
}
