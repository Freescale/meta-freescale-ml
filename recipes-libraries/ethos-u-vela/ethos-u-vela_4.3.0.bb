# Copyright 2023-2025 NXP
SUMMARY = "Neural network model compiler for Arm Ethos-U NPUs"
DESCRIPTION = "The vela tool is used to compile a TensorFlow Lite for Microcontrollers neural network model into an optimised version that can run on an embedded system containing an Arm Ethos-U NPU"
HOMEPAGE = "https://gitlab.arm.com/artificial-intelligence/ethos-u/ethos-u-vela"
BUGTRACKER = "https://gitlab.arm.com/artificial-intelligence/ethos-u/ethos-u-vela/-/issues"
SECTION = "devel/python"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE.txt;md5=e3fc50a88d0a364313df4b21ef20c29e"
DEPENDS = "flatbuffers python3-lxml python3-numpy python3-numpy-native"

SRC_URI = "${VELA_SRC};branch=${SRCBRANCH}"
VELA_SRC ?= "git://github.com/nxp-imx/ethos-u-vela.git;protocol=https"
SRCBRANCH = "lf-6.12.34_2.1.0"
SRCREV = "7c3791e2b659fc3a11e28b2bbc5635bba05434e9"

CVE_PRODUCT = "arm:ethos-u-vela"

inherit setuptools3

RDEPENDS:${PN} += "python3-flatbuffers python3-lxml python3-numpy"

# Models compile on any host; on a target, only the i.MX 93 has an Ethos-U
COMPATIBLE_MACHINE:class-target = "(mx93-nxp-bsp)"

# Vela's Release build strips the regor extension itself, at link time (-s)
# and again in pybind11's post-build step
# nooelint: oelint.vars.insaneskip
INSANE_SKIP:${PN} = "already-stripped"

BBCLASSEXTEND = "native nativesdk"
