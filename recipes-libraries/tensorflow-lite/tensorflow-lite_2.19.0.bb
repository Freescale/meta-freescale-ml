# nooelint: oelint.var.bbclassextend
# Configured per SoC; its host tools are tensorflow-lite-host-tools.
# Copyright 2020-2025 NXP
SUMMARY = "TensorFlow Lite C++ Library"
DESCRIPTION = "TensorFlow Lite runtime for on-device inference: the C++ library and headers, its Python interpreter module, and the label_image, benchmark and evaluation tools"
HOMEPAGE = "https://tensorflow.org"
BUGTRACKER = "https://github.com/tensorflow/tensorflow/issues"
SECTION = "libs"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=4158a261ca7f2525513e31ba9c50ae98"

DEPENDS = "\
    ${BPN}-host-tools-native \
    jpeg \
    python3 \
    python3-numpy-native \
    python3-pip-native \
    python3-pybind11-native \
    python3-wheel-native \
    unzip-native \
    zlib \
"

require tensorflow-lite-${PV}.inc
require tensorflow-lite-deps-${PV}.inc
require recipes-libraries/xnnpack/xnnpack-kleidiai.inc
SRC_URI = "\
    ${TENSORFLOW_LITE_SRC};branch=${SRCBRANCH_tf};name=tf \
    file://tensorflow-lite.pc.in \
"

# Test model for the label_image example, so fetched with the recipe.
# Versioned by its upload date, not by PV; the same file name exists
# under other dates with different content.
# nooelint: oelint.vars.downloadfilename,oelint.vars.srcuridomains
SRC_URI += "https://storage.googleapis.com/download.tensorflow.org/models/mobilenet_v1_2018_08_02/mobilenet_v1_1.0_224_quant.tgz;name=model-mobv1;downloadfilename=mobilenet_v1_1.0_224_quant_2018_08_02.tgz"
SRC_URI[model-mobv1.sha256sum] = "d32432d28673a936b2d6281ab0600c71cf7226dfe4cdcef3012555f691744166"

SRCREV_FORMAT = "tf_kleidiai"

CVE_PRODUCT = "google:tensorflow"

inherit python3native cmake

PACKAGECONFIG ??= "python-example ${PACKAGECONFIG_GPU_DELEGATE}"
PACKAGECONFIG_GPU_DELEGATE = ""
PACKAGECONFIG_GPU_DELEGATE:mx95-nxp-bsp = "gpu-delegate"

PACKAGECONFIG[gpu-delegate] = "-DTFLITE_ENABLE_GPU=on,-DTFLITE_ENABLE_GPU=off"
PACKAGECONFIG[python-example] = ",,,python3-pillow"

EXTRA_OECMAKE = "\
    -DCMAKE_SYSROOT=${PKG_CONFIG_SYSROOT_DIR} \
    -DTFLITE_EVAL_TOOLS=on \
    -DTFLITE_HOST_TOOLS_DIR=${STAGING_BINDIR_NATIVE} \
    -DTFLITE_BUILD_SHARED_LIB=on \
    -DTFLITE_ENABLE_NNAPI=off \
    -DTFLITE_ENABLE_NNAPI_VERBOSE_VALIDATION=on \
    -DTFLITE_ENABLE_RUY=on \
    -DTFLITE_ENABLE_XNNPACK=on \
    -DTFLITE_PYTHON_WRAPPER_BUILD_CMAKE2=on \
    -DTFLITE_ENABLE_EXTERNAL_DELEGATE=on \
    ${S}/tensorflow/lite/ \
"
EXTRA_OECMAKE_BUILD = "benchmark_model label_image"

CXXFLAGS += "-fPIC"

do_configure:prepend() {
    # There is no Fortran compiler in the toolchain, but bitbake sets this variable anyway
    # with unavailable binary.
    export FC=""
}

do_compile:append () {
    # build pip package
      cd ${B}
      CI_BUILD_PYTHON=${PYTHON} BUILD_NUM_JOBS=8 ${S}/tensorflow/lite/tools/pip_package/build_pip_package_with_cmake2.sh ${TARGET_ARCH}
}

do_install() {
    # install libraries
    install -d ${D}${libdir}
    for lib in ${B}/lib*.so*
    do
        cp --no-preserve=ownership -d $lib ${D}${libdir}
    done

    # install header files
    install -d ${D}${includedir}/tensorflow/lite
    cd ${S}/tensorflow/lite
    cp --parents --no-preserve=ownership \
        $(find . -name "*.h*") \
        ${D}${includedir}/tensorflow/lite

    install -d ${D}${includedir}/tensorflow/compiler/mlir/lite
    cd ${S}/tensorflow/compiler/mlir/lite
    cp --parents --no-preserve=ownership \
        $(find . -name "*.h*") \
        ${D}${includedir}/tensorflow/compiler/mlir/lite

    # The generated schema headers static_assert the exact FlatBuffers
    # release they came from: ship that release's headers, the copy the
    # library is built with, where only tensorflow2-lite.pc points
    install -d ${D}${includedir}/tensorflow-lite-flatbuffers
    cp -r --no-preserve=ownership ${TFLITE_DEPS_DIR}/flatbuffers/include/flatbuffers \
        ${D}${includedir}/tensorflow-lite-flatbuffers

    # install version.h from core
    install -d ${D}${includedir}/tensorflow/core/public
    install -m 0644 ${S}/tensorflow/core/public/version.h ${D}${includedir}/tensorflow/core/public

    # install ctstring_internal.h from core
    install -d ${D}${includedir}/tensorflow/core/platform
    install -m 0644 ${S}/tensorflow/core/platform/ctstring_internal.h ${D}${includedir}/tensorflow/core/platform

    # install ctstring_internal.h from tsl
    install -d ${D}${includedir}/tsl/platform
    install -m 0644 ${S}/third_party/xla/third_party/tsl/tsl/platform/ctstring_internal.h ${D}${includedir}/tsl/platform

    # install examples
    install -d ${D}${bindir}/${PN}-${PV}/examples
    install -m 0555 ${B}/examples/label_image/label_image ${D}${bindir}/${PN}-${PV}/examples
    install -m 0555 ${B}/tools/benchmark/benchmark_model ${D}${bindir}/${PN}-${PV}/examples
    install -m 0555 ${B}/tools/evaluation/coco_object_detection_run_eval ${D}${bindir}/${PN}-${PV}/examples
    install -m 0555 ${B}/tools/evaluation/imagenet_image_classification_run_eval ${D}${bindir}/${PN}-${PV}/examples
    install -m 0555 ${B}/tools/evaluation/inference_diff_run_eval ${D}${bindir}/${PN}-${PV}/examples

    # install label_image data
    install -m 0644 ${S}/tensorflow/lite/examples/label_image/testdata/grace_hopper.bmp ${D}${bindir}/${PN}-${PV}/examples
    install -m 0644 ${S}/tensorflow/lite/java/ovic/src/testdata/labels.txt ${D}${bindir}/${PN}-${PV}/examples


    # Install python example
    if ${@bb.utils.contains('PACKAGECONFIG', 'python-example', 'true', 'false', d)}; then
        install -m 0644 ${S}/tensorflow/lite/examples/python/label_image.py ${D}${bindir}/${PN}-${PV}/examples
    fi

    # Install mobilenet tflite file
    install -m 0644 ${UNPACKDIR}/mobilenet_*.tflite ${D}${bindir}/${PN}-${PV}/examples

    # Install pip package
    install -d ${D}/${PYTHON_SITEPACKAGES_DIR}
    ${STAGING_BINDIR_NATIVE}/pip3 install --disable-pip-version-check -vvv --platform linux_${TARGET_ARCH} \
        -t ${D}/${PYTHON_SITEPACKAGES_DIR} --no-cache-dir --no-deps \
        ${B}/tflite_pip/dist/tflite_runtime-*.whl

    # remove the build host info to improve reproducibility
    sed -i "s#${WORKDIR}#/workdir#g" \
        ${D}/${PYTHON_SITEPACKAGES_DIR}/tflite_runtime-${PV}.dist-info/direct_url.json

    # Install pkg-config file
    install -d ${D}${libdir}/pkgconfig
    install -m 0644 ${UNPACKDIR}/tensorflow-lite.pc.in ${D}${libdir}/pkgconfig/tensorflow2-lite.pc
    sed -i 's:@version@:${PV}:g
        s:@libdir@:${libdir}:g
        s:@includedir@:${includedir}:g' ${D}${libdir}/pkgconfig/tensorflow2-lite.pc

    # Fixup ownership of files
    chown -R root:root ${D}
}

PACKAGE_ARCH:imx-generic-bsp = "${MACHINE_SOCARCH}"

FILES:${PN} += "${libdir}/python*"

RDEPENDS:${PN} = "\
    ${RDEPENDS_OPENCL} \
    python3-core \
    python3-ctypes \
    python3-numpy \
"
RDEPENDS_OPENCL = "virtual-opencl-icd"
RDEPENDS_OPENCL:mx8mm-nxp-bsp = ""

# TensorFlow and TensorFlow Lite both exports few files, suppress the error
# SSTATE_ALLOW_OVERLAP_FILES = "${D}${includedir}"
SSTATE_ALLOW_OVERLAP_FILES = "/"

# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_PACKAGE_DEBUG_SPLIT = True
