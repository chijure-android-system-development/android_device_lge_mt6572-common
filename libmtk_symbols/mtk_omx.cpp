// libMtkOmxVdec.so links against this MTK-only AwesomePlayer member. It is only
// reached through a player pointer that MTK's AwesomePlayer hands to the
// decoder; CM's never does, so this only has to satisfy the linker.
#include <stdint.h>

namespace android {

class AwesomePlayer {
public:
    void mtk_omx_get_current_time(int64_t* timeUs);
};

void AwesomePlayer::mtk_omx_get_current_time(int64_t* timeUs) {
    if (timeUs != NULL) {
        *timeUs = 0;
    }
}

} // namespace android
