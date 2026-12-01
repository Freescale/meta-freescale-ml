# Third-party sources onnxruntime 1.22's CMake build would otherwise
# download in do_configure: the cmake/deps.txt archives, fetched with git
# at the commits their tags resolve to, and unpacked under the directory
# names CMake gave them in ${B}, so debug source paths stay as they were.
# Its own patches are replayed after unpack, as its CMake applies them.

ONNXRUNTIME_DEPS_DIR = "${UNPACKDIR}/onnxruntime-deps/_deps"

SRC_URI:append = " \
    git://github.com/abseil/abseil-cpp.git;protocol=https;nobranch=1;name=abseilcpp;destsuffix=onnxruntime-deps/_deps/abseil_cpp-src \
    git://github.com/HowardHinnant/date.git;protocol=https;nobranch=1;name=date;destsuffix=onnxruntime-deps/_deps/date-src \
    git://github.com/dmlc/dlpack.git;protocol=https;nobranch=1;name=dlpack;destsuffix=onnxruntime-deps/_deps/dlpack-src \
    git://github.com/eigen-mirror/eigen.git;protocol=https;nobranch=1;name=eigen3;destsuffix=onnxruntime-deps/_deps/eigen3-src \
    git://github.com/google/flatbuffers.git;protocol=https;nobranch=1;name=flatbuffers;destsuffix=onnxruntime-deps/_deps/flatbuffers-src \
    git://github.com/google/googletest.git;protocol=https;nobranch=1;name=googletest;destsuffix=onnxruntime-deps/_deps/googletest-src \
    git://github.com/microsoft/GSL.git;protocol=https;nobranch=1;name=gsl;destsuffix=onnxruntime-deps/_deps/gsl-src \
    git://github.com/ARM-software/kleidiai.git;protocol=https;nobranch=1;name=kleidiai;destsuffix=onnxruntime-deps/_deps/kleidiai-src \
    git://github.com/boostorg/mp11.git;protocol=https;nobranch=1;name=mp11;destsuffix=onnxruntime-deps/_deps/mp11-src \
    git://github.com/nlohmann/json.git;protocol=https;nobranch=1;name=nlohmannjson;destsuffix=onnxruntime-deps/_deps/nlohmann_json-src \
    git://github.com/onnx/onnx.git;protocol=https;nobranch=1;name=onnx;destsuffix=onnxruntime-deps/_deps/onnx-src \
    git://github.com/protocolbuffers/protobuf.git;protocol=https;nobranch=1;name=protobuf;destsuffix=onnxruntime-deps/_deps/protobuf-src \
    git://github.com/pytorch/cpuinfo.git;protocol=https;nobranch=1;name=pytorchcpuinfo;destsuffix=onnxruntime-deps/_deps/pytorch_cpuinfo-src \
    git://github.com/google/re2.git;protocol=https;nobranch=1;name=re2;destsuffix=onnxruntime-deps/_deps/re2-src \
    git://github.com/dcleblanc/SafeInt.git;protocol=https;nobranch=1;name=safeint;destsuffix=onnxruntime-deps/_deps/safeint-src \
"
SRCREV_abseilcpp = "4447c7562e3bc702ade25105912dce503f0c4010"
SRCREV_date = "6e921e1b1d21e84a5c82416ba7ecd98e33a436d0"
SRCREV_dlpack = "277508879878e0a5b5b43599b1bea11f66eb3c6c"
SRCREV_eigen3 = "1d8b82b0740839c0de7f1242a3585e3390ff5f33"
SRCREV_flatbuffers = "0100f6a5779831fa7a651e4b67ef389a8752bd9b"
SRCREV_googletest = "e39786088138f2749d64e9e90e0f9902daa77c40"
SRCREV_gsl = "a3534567187d2edc428efd3f13466ff75fe5805c"
SRCREV_kleidiai = "a2ad941a8e6fd362878071144bbe229e59e306d8"
SRCREV_mp11 = "0a0b5fb001ce0233ae3a6f99d849c0649e5a7361"
SRCREV_nlohmannjson = "9cca280a4d0ccf0c08f47a99aa71d1b0e52f8d03"
SRCREV_onnx = "b8baa8446686496da4cc8fda09f2b6fe65c2a02c"
SRCREV_protobuf = "f0dc78d7e6e331b8c6bb2d5283e06aa26883ca7c"
SRCREV_pytorchcpuinfo = "8a1772a0c5c447df2d18edf33ec4603a8c9c04a6"
SRCREV_re2 = "6dcd83d60f7944926bfd308cc13979fc53dd69ca"
SRCREV_safeint = "4cafc9196c4da9c817992b20f5253ef967685bf8"

# protoc runs on the build host: deps.txt pins its x86-64 release binary
SRC_URI:append = " https://github.com/protocolbuffers/protobuf/releases/download/v21.12/protoc-21.12-linux-x86_64.zip;name=protoc;downloadfilename=onnxruntime-${PV}-protoc-21.12-linux-x86_64.zip;subdir=onnxruntime-deps/_deps/protoc_binary-src"
SRC_URI[protoc.sha256sum] = "3a4c1e5f2516c639d3079b1586e703fc7bcfa2136d58bda24d1d54f949c315e8"

# With a source directory given, CMake skips the patch step it would run
onnxruntime_deps_patch() {
    for p in flatbuffers:flatbuffers/flatbuffers.patch onnx:onnx/onnx.patch protobuf:protobuf/protobuf_cmake.patch; do
        patch --binary --ignore-whitespace -p1 -d ${ONNXRUNTIME_DEPS_DIR}/${p%%:*}-src < ${S}/cmake/patches/${p#*:}
    done
}
onnxruntime_deps_patch[doc] = "Applies onnxruntime's patches for flatbuffers, onnx and protobuf"
do_unpack[postfuncs] += "onnxruntime_deps_patch"

EXTRA_OECMAKE:append = " \
    -DFETCHCONTENT_FULLY_DISCONNECTED=ON \
    -DFETCHCONTENT_SOURCE_DIR_ABSEIL_CPP=${ONNXRUNTIME_DEPS_DIR}/abseil_cpp-src \
    -DFETCHCONTENT_SOURCE_DIR_DATE=${ONNXRUNTIME_DEPS_DIR}/date-src \
    -DFETCHCONTENT_SOURCE_DIR_DLPACK=${ONNXRUNTIME_DEPS_DIR}/dlpack-src \
    -DFETCHCONTENT_SOURCE_DIR_EIGEN3=${ONNXRUNTIME_DEPS_DIR}/eigen3-src \
    -DFETCHCONTENT_SOURCE_DIR_FLATBUFFERS=${ONNXRUNTIME_DEPS_DIR}/flatbuffers-src \
    -DFETCHCONTENT_SOURCE_DIR_GOOGLETEST=${ONNXRUNTIME_DEPS_DIR}/googletest-src \
    -DFETCHCONTENT_SOURCE_DIR_GSL=${ONNXRUNTIME_DEPS_DIR}/gsl-src \
    -DFETCHCONTENT_SOURCE_DIR_KLEIDIAI=${ONNXRUNTIME_DEPS_DIR}/kleidiai-src \
    -DFETCHCONTENT_SOURCE_DIR_MP11=${ONNXRUNTIME_DEPS_DIR}/mp11-src \
    -DFETCHCONTENT_SOURCE_DIR_NLOHMANN_JSON=${ONNXRUNTIME_DEPS_DIR}/nlohmann_json-src \
    -DFETCHCONTENT_SOURCE_DIR_ONNX=${ONNXRUNTIME_DEPS_DIR}/onnx-src \
    -DFETCHCONTENT_SOURCE_DIR_PROTOBUF=${ONNXRUNTIME_DEPS_DIR}/protobuf-src \
    -DFETCHCONTENT_SOURCE_DIR_PYTORCH_CPUINFO=${ONNXRUNTIME_DEPS_DIR}/pytorch_cpuinfo-src \
    -DFETCHCONTENT_SOURCE_DIR_RE2=${ONNXRUNTIME_DEPS_DIR}/re2-src \
    -DFETCHCONTENT_SOURCE_DIR_SAFEINT=${ONNXRUNTIME_DEPS_DIR}/safeint-src \
    -DFETCHCONTENT_SOURCE_DIR_PROTOC_BINARY=${ONNXRUNTIME_DEPS_DIR}/protoc_binary-src \
"

# Debug paths as CMake's own download in ${B}/_deps produced them; an
# append, because toolchain/gcc.bbclass assigns DEBUG_PREFIX_MAP_EXTRA after
# the recipe
DEBUG_PREFIX_MAP_EXTRA:append = " -ffile-prefix-map=${UNPACKDIR}/onnxruntime-deps=${TARGET_DBGSRC_DIR}"
