# Copyright 2022-2025 NXP
SUMMARY = "TensorFlow Lite host build tools"
DESCRIPTION = "Host tools required for build of TensorFlow Lite C++ Library unit tests and Evaluation Tools"
HOMEPAGE = "https://tensorflow.org"
BUGTRACKER = "https://github.com/tensorflow/tensorflow/issues"
SECTION = "devel"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=4158a261ca7f2525513e31ba9c50ae98"

require tensorflow-lite-${PV}.inc
require tensorflow-lite-deps-tools-${PV}.inc
SRC_URI = "${TENSORFLOW_LITE_SRC};branch=${SRCBRANCH_tf};name=tf"

SRCREV_FORMAT = "tf"

CVE_PRODUCT = "google:tensorflow"

inherit cmake

OECMAKE_SOURCEPATH = "${S}/tensorflow/lite/tools/cmake/native_tools"

BBCLASSEXTEND = "native nativesdk"

EXTRA_OECMAKE = "\
    -DCMAKE_SYSROOT=${PKG_CONFIG_SYSROOT_DIR} \
"

CXXFLAGS += "-fPIC"
