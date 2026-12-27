/*
 * LG KnockON for CM11: enables double-tap-to-wake in the synaptics driver and
 * turns the LG uevent (TOUCH_GESTURE_WAKEUP=WAKEUP) into a POWER key press,
 * which the stock LG framework used to do.
 */
#define LOG_TAG "knockd"

#include <errno.h>
#include <fcntl.h>
#include <stdio.h>
#include <string.h>
#include <unistd.h>
#include <linux/input.h>
#include <linux/uinput.h>
#include <cutils/log.h>
#include <cutils/properties.h>
#include <cutils/uevent.h>

#define LPWG_NOTIFY "/sys/devices/virtual/input/lge_touch/lpwg_notify"
#define WAKE_EVENT  "TOUCH_GESTURE_WAKEUP=WAKEUP"
#define UEVENT_BUF  1024

static int write_str(const char *path, const char *s)
{
    int fd = open(path, O_WRONLY);
    if (fd < 0)
        return -errno;
    int ret = write(fd, s, strlen(s)) < 0 ? -errno : 0;
    close(fd);
    return ret;
}

static int uinput_create(void)
{
    struct uinput_user_dev dev;
    int fd = open("/dev/uinput", O_WRONLY | O_NONBLOCK);
    if (fd < 0)
        return -1;

    memset(&dev, 0, sizeof(dev));
    /* Name selects /system/usr/keylayout/knock_on.kl (POWER WAKE). */
    strlcpy(dev.name, "knock_on", UINPUT_MAX_NAME_SIZE);
    dev.id.bustype = BUS_VIRTUAL;

    if (ioctl(fd, UI_SET_EVBIT, EV_KEY) < 0 ||
            ioctl(fd, UI_SET_EVBIT, EV_SYN) < 0 ||
            ioctl(fd, UI_SET_KEYBIT, KEY_POWER) < 0 ||
            write(fd, &dev, sizeof(dev)) != sizeof(dev) ||
            ioctl(fd, UI_DEV_CREATE) < 0) {
        close(fd);
        return -1;
    }
    return fd;
}

static void emit(int fd, int type, int code, int value)
{
    struct input_event ev;
    memset(&ev, 0, sizeof(ev));
    ev.type = type;
    ev.code = code;
    ev.value = value;
    if (write(fd, &ev, sizeof(ev)) < 0)
        ALOGE("uinput write failed: %s", strerror(errno));
}

static void press_power(int fd)
{
    emit(fd, EV_KEY, KEY_POWER, 1);
    emit(fd, EV_SYN, SYN_REPORT, 0);
    emit(fd, EV_KEY, KEY_POWER, 0);
    emit(fd, EV_SYN, SYN_REPORT, 0);
}

static int is_wake_event(const char *msg, int len)
{
    /* A uevent is a list of NUL-separated "KEY=VALUE" strings. */
    const char *end = msg + len;
    while (msg < end) {
        if (!strcmp(msg, WAKE_EVENT))
            return 1;
        msg += strlen(msg) + 1;
    }
    return 0;
}

int main(void)
{
    char enabled[PROPERTY_VALUE_MAX];
    char msg[UEVENT_BUF + 2];

    property_get("persist.sys.knock_on", enabled, "1");
    int on = strcmp(enabled, "0") != 0;

    /* "1 <mode>": mode 1 = double tap, 0 = off. Applied by the driver on suspend. */
    int ret = write_str(LPWG_NOTIFY, on ? "1 1 0 0 0" : "1 0 0 0 0");
    if (ret < 0) {
        ALOGE("cannot write %s: %s", LPWG_NOTIFY, strerror(-ret));
        return 1;
    }
    ALOGI("knock on %s", on ? "enabled" : "disabled");
    if (!on)
        return 0;

    int ufd = uinput_create();
    if (ufd < 0) {
        ALOGE("cannot create uinput device: %s", strerror(errno));
        return 1;
    }

    int sock = uevent_open_socket(64 * 1024, true);
    if (sock < 0) {
        ALOGE("cannot open uevent socket: %s", strerror(errno));
        return 1;
    }

    for (;;) {
        int n = uevent_kernel_multicast_recv(sock, msg, UEVENT_BUF);
        if (n <= 0)
            continue;
        msg[n] = msg[n + 1] = '\0';
        if (is_wake_event(msg, n)) {
            ALOGI("double tap: waking up");
            press_power(ufd);
        }
    }
    return 0;
}
