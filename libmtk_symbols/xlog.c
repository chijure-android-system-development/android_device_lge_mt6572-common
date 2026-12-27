/* MTK xlog API (libdpframework, libMali, audio blobs). Forwarded to liblog. */
#include <stdarg.h>
#include <stdint.h>
#include <android/log.h>

struct xlog_record {
    const char *tag_str;
    const char *fmt_str;
    int prio;
};

int __xlog_buf_printf(int bufid __attribute__((unused)), const struct xlog_record *rec, ...)
{
    va_list args;
    va_start(args, rec);
    __android_log_vprint(rec->prio, rec->tag_str, rec->fmt_str, args);
    va_end(args);
    return 0;
}

/* Log filtering: report every tag as enabled. */
void xlogf_set_level(int level __attribute__((unused))) {}
int xlogf_get_level(void) { return 0; }
int xlogf_native_tag_is_on(const char *tag __attribute__((unused)), int level __attribute__((unused))) { return 1; }
int xlogf_java_tag_is_on(const char *tag __attribute__((unused)), int level __attribute__((unused))) { return 1; }
int xlogf_native_xtag_is_on(const char *tag __attribute__((unused)), int level __attribute__((unused))) { return 1; }
int xlogf_java_xtag_is_on(const char *tag __attribute__((unused)), int level __attribute__((unused))) { return 1; }
int xlogf_tag_set_level(const char *tag __attribute__((unused)), int level __attribute__((unused))) { return 0; }

void dl_unregister_notify_function(void) {}
void dl_register_notify_function(
        int (*load)(const char *name, uintptr_t address, uintptr_t size) __attribute__((unused)),
        int (*unload)(const char *name, uintptr_t address) __attribute__((unused))) {}
