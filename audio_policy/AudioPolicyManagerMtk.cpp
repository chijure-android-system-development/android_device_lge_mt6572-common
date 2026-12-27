#define LOG_TAG "AudioPolicyManagerMtk"

#include <stdio.h>
#include <hardware_legacy/AudioPolicyManagerBase.h>

namespace android_audio_legacy {

// The MTK audio HAL sets the analog (speaker PGA) gain from a volume hint that
// MTK's own policy sends; without it the speaker amp stays muted. The hint uses
// the maximum index so the level is still applied digitally by AudioFlinger.
class AudioPolicyManagerMtk : public AudioPolicyManagerBase {
public:
    AudioPolicyManagerMtk(AudioPolicyClientInterface *clientInterface)
        : AudioPolicyManagerBase(clientInterface) {}
    virtual ~AudioPolicyManagerMtk() {}

protected:
    virtual status_t checkAndSetVolume(int stream, int index, audio_io_handle_t output,
                                       audio_devices_t device, int delayMs = 0,
                                       bool force = false)
    {
        status_t status = AudioPolicyManagerBase::checkAndSetVolume(
                stream, index, output, device, delayMs, force);
        if (status == NO_ERROR && output == mPrimaryOutput && isStreamActive(stream) &&
                mOutputs.valueFor(output)->mMuteCount[stream] == 0) {
            char param[96];
            snprintf(param, sizeof(param),
                     "volumeStreamType=%d;volumeDevice=%u;volumeIndex=%d",
                     stream, device, mStreams[stream].mIndexMax);
            mpClientInterface->setParameters(0, String8(param), delayMs);
        }
        return status;
    }
};

extern "C" AudioPolicyInterface* createAudioPolicyManager(AudioPolicyClientInterface *clientInterface)
{
    return new AudioPolicyManagerMtk(clientInterface);
}

extern "C" void destroyAudioPolicyManager(AudioPolicyInterface *interface)
{
    delete interface;
}

}; // namespace android_audio_legacy
