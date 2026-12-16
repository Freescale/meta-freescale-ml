# nooelint: oelint.var.bbclassextend
# Configured per SoC; its host tools are tensorflow-lite-host-tools.
# Copyright 2025 NXP
SUMMARY = "LiteRT on-device machine learning runtime"
DESCRIPTION = "Google's open-source high-performance runtime for on-device AI"
HOMEPAGE = "https://ai.google.dev/edge/litert"
BUGTRACKER = "https://github.com/google-ai-edge/LiteRT/issues"
SECTION = "libs"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=86d3f3a95c324c9479bd8986968f4327"

DEPENDS = "\
    jpeg \
    python3 \
    python3-numpy-native \
    python3-pip-native \
    python3-pybind11-native \
    python3-wheel-native \
    tensorflow-lite-host-tools-native \
    unzip-native \
    zlib \
"

require litert-${PV}.inc
require litert-deps-${PV}.inc
require recipes-libraries/xnnpack/xnnpack-kleidiai.inc

# The CMake build's third-party sources come from their own hosts
# (Eigen on gitlab.com, KleidiAI on gitlab.arm.com)
# nooelint: oelint.vars.srcuridomains
SRC_URI = "${LITERT_SRC};branch=${SRCBRANCH_litert};name=litert"

SRCREV_FORMAT = "litert_kleidiai"

CVE_PRODUCT = "google:litert"

inherit python3native cmake

PACKAGECONFIG ??= "python-example ${PACKAGECONFIG_GPU_DELEGATE}"
PACKAGECONFIG_GPU_DELEGATE = ""
PACKAGECONFIG_GPU_DELEGATE:mx95-nxp-bsp = "gpu-delegate"

PACKAGECONFIG[gpu-delegate] = "-DTFLITE_ENABLE_GPU=on,-DTFLITE_ENABLE_GPU=off"
PACKAGECONFIG[python-example] = ",,,python3-pillow"

EXTRA_OECMAKE = "\
    -DCMAKE_SYSROOT=${PKG_CONFIG_SYSROOT_DIR} \
    -DTFLITE_HOST_TOOLS_DIR=${STAGING_BINDIR_NATIVE} \
    -DTFLITE_ENABLE_NNAPI=off \
    -DTFLITE_ENABLE_NNAPI_VERBOSE_VALIDATION=on \
    -DTFLITE_ENABLE_RUY=on \
    -DTFLITE_ENABLE_XNNPACK=on \
    -DTFLITE_ENABLE_EXTERNAL_DELEGATE=on \
    -DTFLITE_PYTHON_WRAPPER_BUILD=on \
    ${S}/tflite/ \
"

CXXFLAGS += "-fPIC -ffile-prefix-map=${WORKDIR}="

do_configure:prepend() {
    # There is no Fortran compiler in the toolchain, but bitbake sets this variable anyway
    # with unavailable binary.
    export FC=""
}

do_compile:append () {
    # build pip package
    cd ${B}
    CI_BUILD_PYTHON=${PYTHON} BUILD_NUM_JOBS=8 ${S}/tflite/tools/pip_package/build_pip_package_with_cmake_yocto.sh ${TARGET_ARCH}
}

do_install() {
    # Install pip package
    install -d ${D}/${PYTHON_SITEPACKAGES_DIR}
    ${STAGING_BINDIR_NATIVE}/pip3 install --disable-pip-version-check -vvv --platform linux_${TARGET_ARCH} \
        -t ${D}/${PYTHON_SITEPACKAGES_DIR} --no-cache-dir --no-deps \
        ${B}/litert_pip/dist/ai_edge_litert-*.whl

    # remove the build host info to improve reproducibility
    sed -i "s#${WORKDIR}#/workdir#g" \
        ${D}/${PYTHON_SITEPACKAGES_DIR}/ai_edge_litert-${PV}.dist-info/direct_url.json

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
SSTATE_ALLOW_OVERLAP_FILES = "/"

# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_PACKAGE_DEBUG_SPLIT = True
