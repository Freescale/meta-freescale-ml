# nooelint: oelint.var.bbclassextend
# Demos that run models on the i.MX 93 NPU; no host use.
SUMMARY = "The eiq examples based on Tf-lite"
DESCRIPTION = "Python demos of the NXP eIQ machine learning software that run TensorFlow Lite models for image classification, object detection, face recognition, gesture detection and driver monitoring, optionally offloaded to an NPU through an external delegate. The models are fetched at run time by download_models.py."
HOMEPAGE = "https://github.com/nxp-imx/eiq-example"
BUGTRACKER = "https://github.com/Freescale/meta-freescale-ml/issues"
SECTION = "devel/python"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=86d3f3a95c324c9479bd8986968f4327"

SRC_URI = "${EIQ_EXAMPLES_SRC};branch=${SRCBRANCH}"
EIQ_EXAMPLES_SRC ?= "git://github.com/nxp-imx/eiq-example.git;protocol=https"
SRCBRANCH = "lf-6.12.34_2.1.0"
SRCREV = "a900ed92dd27f79e832dca7b184c7f621ea0c97f"

CVE_PRODUCT = "nxp:eiq-example"

do_install () {
    # install scripts to /usr/bin
    install -d ${D}${bindir}/${PN}-${PV}/
    install -m 0644 ${S}/download_models.py ${D}${bindir}/${PN}-${PV}/
    cp -r ${S}/dms ${D}${bindir}/${PN}-${PV}/
    cp -r ${S}/face_recognition ${D}${bindir}/${PN}-${PV}/
    cp -r ${S}/image_classification ${D}${bindir}/${PN}-${PV}/
    cp -r ${S}/object_detection ${D}${bindir}/${PN}-${PV}/
    cp -r ${S}/gesture_detection ${D}${bindir}/${PN}-${PV}/
}

RDEPENDS:${PN} = "\
    python3-compression \
    python3-core \
    python3-numpy \
    python3-opencv \
    python3-pillow \
    python3-requests \
    tensorflow-lite \
"

#Only support imx93 currently, will add other plantform support.
COMPATIBLE_MACHINE = "(mx93-nxp-bsp)"
