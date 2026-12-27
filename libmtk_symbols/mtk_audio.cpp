// MTK extensions libaudio.primary.default.so expects in libmedia.
// Minimal declarations on purpose: only the mangled names have to match,
// and the real AudioSystem/IInterface headers must not be pulled in.
#include <stdint.h>
#include <sys/types.h>
#include <utils/RefBase.h>
#include <utils/StrongPointer.h>

namespace android {

class AudioSystem {
public:
    static bool getVoiceUnlockDLInstance();
    static int GetVoiceUnlockDLLatency();
    static int SetVoiceUnlockSRC(uint outSR, uint outChannel);
    static bool stopVoiceUnlockDL();
    static bool startVoiceUnlockDL();
    static int ReadRefFromRing(void* buf, uint32_t datasz, void* DLtime);
    static int GetVoiceUnlockULTime(void* DLtime);
    static void freeVoiceUnlockDLInstance();
};

bool AudioSystem::getVoiceUnlockDLInstance() { return false; }
int  AudioSystem::GetVoiceUnlockDLLatency() { return 0; }
int  AudioSystem::SetVoiceUnlockSRC(uint, uint) { return 0; }
bool AudioSystem::stopVoiceUnlockDL() { return false; }
bool AudioSystem::startVoiceUnlockDL() { return false; }
int  AudioSystem::ReadRefFromRing(void*, uint32_t, void*) { return 0; }
int  AudioSystem::GetVoiceUnlockULTime(void*) { return 0; }
void AudioSystem::freeVoiceUnlockDLInstance() {}

class IBinder;

// Matv/FM control service: does not exist on CM, so there is never an interface.
class IATVCtrlService : public RefBase {
public:
    static sp<IATVCtrlService> asInterface(const sp<IBinder>& obj);
};

sp<IATVCtrlService> IATVCtrlService::asInterface(const sp<IBinder>&) { return NULL; }

} // namespace android
