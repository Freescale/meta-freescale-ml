# nooelint: oelint.var.bbclassextend
# Drives the i.MX 93 Ethos-U NPU; target hardware only.
SUMMARY = "The Linux driver stack for Arm(R) Ethos(TM)-U NPU"
DESCRIPTION = "The Linux driver stack for Arm(R) Ethos(TM)-U provides an example of how a rich operating system like Linux can dispatch inferences to an Arm Cortex(R)-M subsystem, consisting of an Arm Cortex-M of choice and an Arm Ethos-U NPU."
HOMEPAGE = "https://github.com/nxp-imx/ethos-u-driver-stack-imx"
BUGTRACKER = "https://github.com/Freescale/meta-freescale-ml/issues"
SECTION = "libs"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE.txt;md5=e3fc50a88d0a364313df4b21ef20c29e"

DEPENDS = "flatbuffers python3-pybind11 python3-pybind11-native"

SRC_URI = "${ETHOS_U_SRC};branch=${SRCBRANCH} \
           file://0001-ethosu.hpp-Fix-gcc15-build-issues.patch"
ETHOS_U_SRC ?= "git://github.com/nxp-imx/ethos-u-driver-stack-imx.git;protocol=https"
SRCBRANCH = "lf-6.12.34_2.1.0"
SRCREV = "caf5daf63fc2a69733eb92387ba69bef033926b3"

CVE_PRODUCT = "arm:ethos-u-linux-driver-stack"

inherit cmake setuptools3

SETUPTOOLS_BUILD_ARGS = "build_ext --library-dirs ${B}/driver_library"

EXTRA_OECMAKE += "\
    -DCMAKE_POLICY_VERSION_MINIMUM=3.5 \
"

do_configure() {
    cmake_do_configure
}

do_compile:prepend() {
    cmake_do_compile
}

do_install:prepend() {
    cmake_do_install
}

RDEPENDS:${PN} = "flatbuffers python3-numpy python3-pillow"

COMPATIBLE_MACHINE = "(mx93-nxp-bsp)"
