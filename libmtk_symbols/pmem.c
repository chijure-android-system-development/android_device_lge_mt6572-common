/* MTK pmem API used by libdpframework / libJpgDecPipe. */
#include <errno.h>
#include <fcntl.h>
#include <unistd.h>
#include <sys/ioctl.h>

#define PMEM_DEV "/dev/pmem_multimedia"

struct pmem_region {
    unsigned long offset;
    unsigned long len;
};

#define PMEM_GET_PHYS    _IOW('p', 1, struct pmem_region)
#define PMEM_ALLOCATE    _IOW('p', 5, unsigned int)
#define PMEM_CACHE_FLUSH _IOW('p', 8, struct pmem_region)

int pmem_alloc(unsigned int size, int *pfd)
{
    int fd = open(PMEM_DEV, O_RDWR);
    if (fd < 0)
        return -errno;
    if (ioctl(fd, PMEM_ALLOCATE, size) < 0) {
        int e = errno;
        close(fd);
        return -e;
    }
    *pfd = fd;
    return 0;
}

int pmem_alloc_sync(unsigned int size, int *pfd)
{
    return pmem_alloc(size, pfd);
}

int pmem_free(int fd)
{
    if (fd >= 0)
        close(fd);
    return 0;
}

int pmem_get_phys(int fd, unsigned int *addr)
{
    struct pmem_region region;
    if (ioctl(fd, PMEM_GET_PHYS, &region) < 0)
        return -errno;
    *addr = region.offset;
    return 0;
}

/* C++ symbol in the stock libcutils: pmem_cache_flush(int, unsigned int, unsigned int). */
int _Z16pmem_cache_flushijj(int fd, unsigned int offset, unsigned int len)
{
    struct pmem_region region;
    region.offset = offset;
    region.len = len;
    return ioctl(fd, PMEM_CACHE_FLUSH, &region) < 0 ? -errno : 0;
}
