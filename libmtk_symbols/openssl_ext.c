/*
 * MTK OpenSSL extension used by libssladp.so (mtk_agpsd, SUPL/AGPS): like
 * X509_STORE_load_locations() but with the certificate format (1 = PEM,
 * 2 = ASN1). OpenSSL is resolved at run time so this preloaded library does
 * not pull libcrypto into every process.
 */
#include <dlfcn.h>
#include <stddef.h>

#define X509_L_FILE_LOAD 1
#define X509_L_ADD_DIR   2

typedef void *(*method_fn)(void);
typedef void *(*add_lookup_fn)(void *store, void *method);
typedef int (*lookup_ctrl_fn)(void *ctx, int cmd, const char *argc, long argl, char **ret);

int X509_STORE_load_locations_ext(void *store, const char *file, const char *path, int type)
{
    add_lookup_fn add_lookup = (add_lookup_fn)dlsym(RTLD_DEFAULT, "X509_STORE_add_lookup");
    lookup_ctrl_fn lookup_ctrl = (lookup_ctrl_fn)dlsym(RTLD_DEFAULT, "X509_LOOKUP_ctrl");
    method_fn lookup_file = (method_fn)dlsym(RTLD_DEFAULT, "X509_LOOKUP_file");
    method_fn lookup_dir = (method_fn)dlsym(RTLD_DEFAULT, "X509_LOOKUP_hash_dir");
    void *lookup;

    if (!add_lookup || !lookup_ctrl || !lookup_file || !lookup_dir)
        return 0;

    if (file != NULL) {
        lookup = add_lookup(store, lookup_file());
        if (lookup == NULL || lookup_ctrl(lookup, X509_L_FILE_LOAD, file, type, NULL) != 1)
            return 0;
    }
    if (path != NULL) {
        lookup = add_lookup(store, lookup_dir());
        if (lookup == NULL || lookup_ctrl(lookup, X509_L_ADD_DIR, path, type, NULL) != 1)
            return 0;
    }
    if (file == NULL && path == NULL)
        return 0;
    return 1;
}
