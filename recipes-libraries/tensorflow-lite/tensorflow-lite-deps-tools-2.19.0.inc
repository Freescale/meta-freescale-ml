# Third-party sources of the TensorFlow Lite 2.19 native tools (flatc,
# protoc), which its CMake build would otherwise download in do_configure,
# pinned to the revisions tensorflow/lite/tools/cmake/modules names.
# Each unpacks under the directory name CMake gave it in ${B}, so debug
# source paths stay as they were.

TFLITE_DEPS_DIR = "${UNPACKDIR}/tflite-deps"

SRC_URI:append = " \
    git://github.com/google/flatbuffers.git;protocol=https;branch=master;rev=e6463926479bd6b330cbcf673f7e917803fd5831;name=flatbuffers;destsuffix=tflite-deps/flatbuffers \
    git://github.com/protocolbuffers/protobuf.git;protocol=https;branch=main;rev=90b73ac3f0b10320315c2ca0d03a5a9b095d2f66;name=protobuf;destsuffix=tflite-deps/protobuf \
"

EXTRA_OECMAKE:append = " \
    -DFETCHCONTENT_FULLY_DISCONNECTED=ON \
    -DFETCHCONTENT_SOURCE_DIR_FLATBUFFERS=${TFLITE_DEPS_DIR}/flatbuffers \
    -DFETCHCONTENT_SOURCE_DIR_PROTOBUF=${TFLITE_DEPS_DIR}/protobuf \
"

# Debug paths as CMake's own download in ${B} produced them; an append,
# because toolchain/gcc.bbclass assigns DEBUG_PREFIX_MAP_EXTRA after the recipe
DEBUG_PREFIX_MAP_EXTRA:append = " -ffile-prefix-map=${TFLITE_DEPS_DIR}=${TARGET_DBGSRC_DIR}"
