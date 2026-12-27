#include <MtpTypes.h>
#include <system/audio.h>
#include <StrongPointer.h>
#include <media/IAudioFlinger.h>
#include <hardware/audio.h>
#include <stdlib.h>
#include <dlfcn.h>
#include <stdio.h>
#include <string.h>

// The stock HAL only sets up an FM capture path for MediaTek's own device
// number; CM11 uses a different one for the FM tuner input.
#define CM_DEVICE_IN_FM ((audio_devices_t)0x80008000u)
#define MTK_DEVICE_IN_FM ((audio_devices_t)0x88000000u)

extern "C"
{
	struct legacy_audio_module {
	    struct audio_module module;
	};

	static int (*mtk_open_input_stream)(struct audio_hw_device *, audio_io_handle_t,
			audio_devices_t, struct audio_config *, struct audio_stream_in **);
	static int (*mtk_in_set_parameters)(struct audio_stream *, const char *);

	static int in_set_parameters(struct audio_stream *stream, const char *kvpairs)
	{
		char from[32], to[32], fixed[256];
		snprintf(from, sizeof(from), "routing=%d", (int)CM_DEVICE_IN_FM);
		snprintf(to, sizeof(to), "routing=%d", (int)MTK_DEVICE_IN_FM);
		const char *found = strstr(kvpairs, from);
		if (found == NULL) {
			return mtk_in_set_parameters(stream, kvpairs);
		}
		snprintf(fixed, sizeof(fixed), "%.*s%s%s", (int)(found - kvpairs), kvpairs,
				to, found + strlen(from));
		return mtk_in_set_parameters(stream, fixed);
	}

	static int adev_open_input_stream(struct audio_hw_device *dev, audio_io_handle_t handle,
			audio_devices_t devices, struct audio_config *config,
			struct audio_stream_in **stream_in)
	{
		bool fm = devices == CM_DEVICE_IN_FM;
		int status = mtk_open_input_stream(dev, handle, fm ? MTK_DEVICE_IN_FM : devices,
				config, stream_in);
		if (status == 0 && fm) {
			struct audio_stream *common = &(*stream_in)->common;
			if (common->set_parameters != in_set_parameters) {
				mtk_in_set_parameters = common->set_parameters;
				common->set_parameters = in_set_parameters;
			}
		}
		return status;
	}

	static int legacy_adev_open(const hw_module_t *module, const char *name,
		                hw_device_t **device)
	{
		void *hdl;
		struct legacy_audio_module *hmi;

		hdl = dlopen("libaudio.primary.default.so", RTLD_NOW | RTLD_LOCAL);
		if (hdl == NULL) {
			ALOGE("MTK Audio loadLibrary() failed to open %s", dlerror());
			return -1;
		}

		hmi = (struct legacy_audio_module *)dlsym(hdl, HAL_MODULE_INFO_SYM_AS_STR);
		if (hmi == NULL) {
			ALOGE("MTK Audio loadLibrary() could not find symbol %s",HAL_MODULE_INFO_SYM_AS_STR);
			return -1;
		}

		int status = hmi->module.common.methods->open(module, name, device);
		if (status == 0) {
			struct audio_hw_device *dev = (struct audio_hw_device *)*device;
			mtk_open_input_stream = dev->open_input_stream;
			dev->open_input_stream = adev_open_input_stream;
		}
		return status;
	}

	static struct hw_module_methods_t legacy_audio_module_methods = {
	open:
		legacy_adev_open
	};

	struct legacy_audio_module HAL_MODULE_INFO_SYM = {
	    module: {
		common: {
		    tag: HARDWARE_MODULE_TAG,
		    module_api_version: AUDIO_MODULE_API_VERSION_0_1,
		    hal_api_version: HARDWARE_HAL_API_VERSION,
		    id: AUDIO_HARDWARE_MODULE_ID,
		    name: "MTK Audio HW HAL",
		    author: "The Android Open Source Project",
		    methods: &legacy_audio_module_methods,
		    dso : NULL,
		    reserved : {0},
		},
	    },
	};
}
