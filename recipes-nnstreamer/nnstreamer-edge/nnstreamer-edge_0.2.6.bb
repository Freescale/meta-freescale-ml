SUMMARY = "NNStreamer-Edge library"
DESCRIPTION = "Remote source nodes for NNStreamer pipelines without GStreamer dependencies"
HOMEPAGE = "https://github.com/nnstreamer/nnstreamer-edge"
BUGTRACKER = "https://github.com/nnstreamer/nnstreamer-edge/issues"
SECTION = "libs"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=095e13fef457e259d3bc155d0ed859f1"

DEPENDS = "\
    gtest \
"

NNS_EDGE_SRC ?= "git://github.com/nnstreamer/nnstreamer-edge.git;protocol=https"
SRCBRANCH = "prod/tizen-9.0"
SRC_URI = "${NNS_EDGE_SRC};branch=${SRCBRANCH} \
           file://0001-CMakeLists.txt-Update-cmake_minimum_required-to-3.5.patch \
           file://0002-Build-Compile-on-Ubuntu-26.04-gcc-15-C23-gtest-1.17.patch"
SRCREV = "e73acb740dce3ecbf8a650f45fab790afb400a95"

CVE_PRODUCT = "nnstreamer:nnstreamer-edge"

inherit cmake pkgconfig

EXTRA_OECMAKE = "\
    -DENABLE_TEST=ON \
"

# The build produces a mix of versioned and unversioned libs, so custom packaging is required
FILES_SOLIBSDEV:remove = "${libdir}/lib*${SOLIBSDEV}"
FILES:${PN} += "${libdir}/libnnstreamer-edge-custom-test${SOLIBSDEV}"
FILES:${PN}-dev += "${libdir}/libnnstreamer-edge${SOLIBSDEV}"

BBCLASSEXTEND = "native nativesdk"
