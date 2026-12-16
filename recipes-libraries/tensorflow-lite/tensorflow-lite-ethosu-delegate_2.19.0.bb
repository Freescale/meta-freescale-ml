# nooelint: oelint.var.bbclassextend
# Delegate for the i.MX 93 Ethos-U NPU; target hardware only.
# Copyright 2020-2025 NXP
SUMMARY = "TensorFlow Lite Ethos-U Delegate"
DESCRIPTION = "TensorFlow Lite delegate that offloads supported operations to the Arm Ethos-U NPU through the Ethos-U driver stack"
HOMEPAGE = "https://github.com/nxp-imx/tflite-ethosu-delegate-imx"
BUGTRACKER = "https://github.com/Freescale/meta-freescale-ml/issues"
SECTION = "libs"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=86d3f3a95c324c9479bd8986968f4327"

DEPENDS = "ethos-u-driver-stack tensorflow-lite tensorflow-lite-host-tools-native"

require tensorflow-lite-${PV}.inc
require tensorflow-lite-deps-${PV}.inc
require recipes-libraries/xnnpack/xnnpack-kleidiai.inc
require recipes-libraries/tflite-delegate/tflite-delegate-abseil.inc

TENSORFLOW_LITE_ETHOSU_DELEGATE_SRC ?= "git://github.com/nxp-imx/tflite-ethosu-delegate-imx.git;protocol=https"
SRCBRANCH_ethosu = "lf-6.12.34_2.1.0"
SRCREV_ethosu = "b6e7baa28be57196e14535e8a8c94a40c8f959eb"

SRCREV_FORMAT = "ethosu_tf"

# The CMake build's third-party sources come from their own hosts
# (Eigen on gitlab.com, KleidiAI on gitlab.arm.com)
# nooelint: oelint.vars.srcuridomains
SRC_URI = "${TENSORFLOW_LITE_ETHOSU_DELEGATE_SRC};branch=${SRCBRANCH_ethosu};name=ethosu \
           ${TENSORFLOW_LITE_SRC};branch=${SRCBRANCH_tf};name=tf;destsuffix=tfgit \
           file://0001-ethosu_drv.h-Fix-gcc15-build-issues.patch \
"

CVE_PRODUCT = "nxp:tflite-ethosu-delegate"

inherit python3native cmake

EXTRA_OECMAKE = "-DCMAKE_SYSROOT=${PKG_CONFIG_SYSROOT_DIR}"
EXTRA_OECMAKE += "\
    -DTFLITE_HOST_TOOLS_DIR=${STAGING_BINDIR_NATIVE} \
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
}

# A boolean for BitBake; oelint-adv 9.11.2 does not know unquoted booleans.
# nooelint: oelint.vars.valuequoted
INHIBIT_PACKAGE_DEBUG_SPLIT = True

# Output library is unversioned
SOLIBS = ".so"
FILES_SOLIBSDEV = ""

COMPATIBLE_MACHINE = "(mx93-nxp-bsp)"
