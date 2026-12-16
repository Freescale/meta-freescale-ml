# nooelint: oelint.var.bbclassextend
# Delegate for the i.MX 8 GPU/NPU via OpenVX; target hardware only.
# Copyright 2020-2025 NXP
SUMMARY = "TensorFlow Lite VX Delegate"
DESCRIPTION = "TensorFlow Lite delegate that offloads supported operations to the Vivante GPU or NPU through TIM-VX"
HOMEPAGE = "https://github.com/nxp-imx/tflite-vx-delegate-imx"
BUGTRACKER = "https://github.com/Freescale/meta-freescale-ml/issues"
SECTION = "libs"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=7d6260e4f3f6f85de05af9c8f87e6fb5"

DEPENDS = "tensorflow-lite tensorflow-lite-host-tools-native tim-vx"

require tensorflow-lite-${PV}.inc
require tensorflow-lite-deps-${PV}.inc
require recipes-libraries/xnnpack/xnnpack-kleidiai.inc

TENSORFLOW_LITE_VX_DELEGATE_SRC ?= "git://github.com/nxp-imx/tflite-vx-delegate-imx.git;protocol=https"
SRCBRANCH_vx = "lf-6.12.34_2.1.0"
SRCREV_vx = "5d7eb90dc208b4a9625d6a1ba7458a623894bc48"

SRCREV_FORMAT = "vx_tf"

# The CMake build's third-party sources come from their own hosts
# (Eigen on gitlab.com, KleidiAI on gitlab.arm.com)
# nooelint: oelint.vars.srcuridomains
SRC_URI = "${TENSORFLOW_LITE_VX_DELEGATE_SRC};branch=${SRCBRANCH_vx};name=vx \
           ${TENSORFLOW_LITE_SRC};branch=${SRCBRANCH_tf};name=tf;destsuffix=tfgit \
"

CVE_PRODUCT = "nxp:tflite-vx-delegate"

inherit python3native cmake

EXTRA_OECMAKE = "-DCMAKE_SYSROOT=${PKG_CONFIG_SYSROOT_DIR}"
EXTRA_OECMAKE += "\
    -DTFLITE_HOST_TOOLS_DIR=${STAGING_BINDIR_NATIVE} \
    -DTIM_VX_INSTALL=${STAGING_DIR_HOST}/usr \
    -DFETCHCONTENT_SOURCE_DIR_TENSORFLOW=${UNPACKDIR}/tfgit \
    -DTFLITE_LIB_LOC=${STAGING_DIR_HOST}${libdir}/libtensorflow-lite.so \
    ${S} \
"

CXXFLAGS += "-fPIC"

do_configure:prepend() {
    # There is no Fortran compiler in the toolchain, but bitbake sets this variable anyway
    # with unavailable binary.
    export FC=""
}

do_install() {
    # install libraries
    install -d ${D}${libdir}
    for lib in ${B}/lib*.so*
    do
        cp --no-preserve=ownership -d $lib ${D}${libdir}
    done

    # install header files
    install -d ${D}${includedir}/tensorflow-lite-vx-delegate
    cd ${S}
    cp --parents --no-preserve=ownership \
        $(find . -name "*.h*") \
        ${D}${includedir}/tensorflow-lite-vx-delegate

}

# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_PACKAGE_DEBUG_SPLIT = True

# Output library is unversioned
SOLIBS = ".so"
FILES_SOLIBSDEV = ""

COMPATIBLE_MACHINE = "(^$)"
COMPATIBLE_MACHINE:imxgpu3d = "(mx8-nxp-bsp)"
COMPATIBLE_MACHINE:mx8mm-nxp-bsp = "(^$)"
