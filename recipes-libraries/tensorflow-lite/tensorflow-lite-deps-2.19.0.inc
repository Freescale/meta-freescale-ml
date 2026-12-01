# Third-party sources the TensorFlow Lite 2.19 CMake build would otherwise
# download in do_configure, pinned to the revisions it names in
# tensorflow/lite/tools/cmake/modules and tensorflow/lite/cmake (fft2d's
# v1.0 tarball as its git tag).
# Each unpacks under the directory name CMake gave it in ${B}, so debug
# source paths stay as they were.

TFLITE_DEPS_DIR = "${UNPACKDIR}/tflite-deps"

# pthreadpool clones FXdiv's master; fxdiv's rev is the commit it resolves to
SRC_URI:append = " \
    git://github.com/abseil/abseil-cpp.git;protocol=https;branch=lts_2023_08_02;rev=fb3621f4f897824c0dbe0615fa94543df6192f30;name=abseil;destsuffix=tflite-deps/abseil-cpp \
    git://github.com/pytorch/cpuinfo.git;protocol=https;branch=main;rev=8a1772a0c5c447df2d18edf33ec4603a8c9c04a6;name=cpuinfo;destsuffix=tflite-deps/cpuinfo \
    git://gitlab.com/libeigen/eigen.git;protocol=https;branch=master;rev=33d0937c6bdf5ec999939fb17f2a553183d14a74;name=eigen;destsuffix=tflite-deps/eigen \
    git://github.com/google/farmhash.git;protocol=https;branch=master;rev=0d859a811870d10f53a594927d0d0b97573ad06d;name=farmhash;destsuffix=tflite-deps/farmhash \
    git://github.com/google/flatbuffers.git;protocol=https;branch=master;rev=e6463926479bd6b330cbcf673f7e917803fd5831;name=flatbuffers;destsuffix=tflite-deps/flatbuffers \
    git://github.com/google/gemmlowp.git;protocol=https;branch=master;rev=16e8662c34917be0065110bfcd9cc27d30f52fdf;name=gemmlowp;destsuffix=tflite-deps/gemmlowp \
    git://github.com/jax-ml/ml_dtypes.git;protocol=https;branch=main;rev=00d98cd92ade342fef589c0470379abb27baebe9;name=mldtypes;destsuffix=tflite-deps/ml_dtypes \
    git://github.com/protocolbuffers/protobuf.git;protocol=https;branch=main;rev=90b73ac3f0b10320315c2ca0d03a5a9b095d2f66;name=protobuf;destsuffix=tflite-deps/protobuf \
    git://github.com/google/ruy.git;protocol=https;branch=master;rev=3286a34cc8de6149ac6844107dfdffac91531e72;name=ruy;destsuffix=tflite-deps/ruy \
    git://github.com/google/XNNPACK.git;protocol=https;branch=master;rev=6a834a09c53765bea56b8aea9a644a90564fe3a5;name=xnnpack;destsuffix=tflite-deps/xnnpack \
    git://github.com/Maratyszcza/pthreadpool.git;protocol=https;branch=master;rev=4fe0e1e183925bf8cfa6aae24237e724a96479b8;name=pthreadpool;destsuffix=tflite-deps/pthreadpool-source \
    git://github.com/Maratyszcza/FP16.git;protocol=https;branch=master;rev=0a92994d729ff76a58f692d3028ca1b64b145d91;name=fp16;destsuffix=tflite-deps/FP16-source \
    git://github.com/Maratyszcza/FXdiv.git;protocol=https;branch=master;rev=63058eff77e11aa15bf531df5dd34395ec3017c8;name=fxdiv;destsuffix=tflite-deps/FXdiv-source \
    git://github.com/petewarden/OouraFFT.git;protocol=https;branch=master;rev=c6fd2dd6d21397baa6653139d31d84540d5449a2;name=fft2d;destsuffix=tflite-deps/fft2d \
"

# Only the GPU delegate needs the Khronos headers
SRC_URI:append = " ${@bb.utils.contains('PACKAGECONFIG', 'gpu-delegate', ' \
    git://github.com/KhronosGroup/OpenCL-Headers.git;protocol=https;branch=main;rev=dcd5bede6859d26833cd85f0d6bbcee7382dc9b3;name=openclheaders;destsuffix=tflite-deps/opencl_headers \
    git://github.com/KhronosGroup/Vulkan-Headers.git;protocol=https;branch=main;rev=32c07c0c5334aea069e518206d75e002ccd85389;name=vulkanheaders;destsuffix=tflite-deps/vulkan_headers \
    git://github.com/KhronosGroup/OpenGL-Registry.git;protocol=https;branch=main;rev=0cb0880d91581d34f96899c86fc1bf35627b4b81;name=openglheaders;destsuffix=tflite-deps/opengl_headers \
    git://github.com/KhronosGroup/EGL-Registry.git;protocol=https;branch=main;rev=649981109e263b737e7735933c90626c29a306f2;name=eglheaders;destsuffix=tflite-deps/egl_headers \
', '', d)}"

EXTRA_OECMAKE:append = " \
    -DFETCHCONTENT_FULLY_DISCONNECTED=ON \
    -DFETCHCONTENT_SOURCE_DIR_ABSEIL-CPP=${TFLITE_DEPS_DIR}/abseil-cpp \
    -DFETCHCONTENT_SOURCE_DIR_CPUINFO=${TFLITE_DEPS_DIR}/cpuinfo \
    -DFETCHCONTENT_SOURCE_DIR_EIGEN=${TFLITE_DEPS_DIR}/eigen \
    -DFETCHCONTENT_SOURCE_DIR_FARMHASH=${TFLITE_DEPS_DIR}/farmhash \
    -DFETCHCONTENT_SOURCE_DIR_FFT2D=${TFLITE_DEPS_DIR}/fft2d \
    -DFETCHCONTENT_SOURCE_DIR_FLATBUFFERS=${TFLITE_DEPS_DIR}/flatbuffers \
    -DFETCHCONTENT_SOURCE_DIR_GEMMLOWP=${TFLITE_DEPS_DIR}/gemmlowp \
    -DFETCHCONTENT_SOURCE_DIR_ML_DTYPES=${TFLITE_DEPS_DIR}/ml_dtypes \
    -DFETCHCONTENT_SOURCE_DIR_PROTOBUF=${TFLITE_DEPS_DIR}/protobuf \
    -DFETCHCONTENT_SOURCE_DIR_RUY=${TFLITE_DEPS_DIR}/ruy \
    -DFETCHCONTENT_SOURCE_DIR_XNNPACK=${TFLITE_DEPS_DIR}/xnnpack \
    -DPTHREADPOOL_SOURCE_DIR=${TFLITE_DEPS_DIR}/pthreadpool-source \
    -DFP16_SOURCE_DIR=${TFLITE_DEPS_DIR}/FP16-source \
    -DFXDIV_SOURCE_DIR=${TFLITE_DEPS_DIR}/FXdiv-source \
    ${@bb.utils.contains('PACKAGECONFIG', 'gpu-delegate', ' \
        -DFETCHCONTENT_SOURCE_DIR_OPENCL_HEADERS=${TFLITE_DEPS_DIR}/opencl_headers \
        -DFETCHCONTENT_SOURCE_DIR_VULKAN_HEADERS=${TFLITE_DEPS_DIR}/vulkan_headers \
        -DFETCHCONTENT_SOURCE_DIR_OPENGL_HEADERS=${TFLITE_DEPS_DIR}/opengl_headers \
        -DFETCHCONTENT_SOURCE_DIR_EGL_HEADERS=${TFLITE_DEPS_DIR}/egl_headers \
    ', '', d)} \
"

# Debug paths as CMake's own download in ${B} produced them; an append,
# because toolchain/gcc.bbclass assigns DEBUG_PREFIX_MAP_EXTRA after the recipe
DEBUG_PREFIX_MAP_EXTRA:append = " -ffile-prefix-map=${TFLITE_DEPS_DIR}=${TARGET_DBGSRC_DIR}"
