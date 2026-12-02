# nooelint: oelint.var.bbclassextend
# Installs a target example and its runtime deps, not PyTorch itself.
# Copyright 2020-2024 NXP
SUMMARY = "Tensors and Dynamic neural networks in Python with strong GPU acceleration"
DESCRIPTION = "PyTorch is a Python package providing tensor computation with strong GPU acceleration and deep neural networks built on a tape-based autograd system. This recipe installs the example from the NXP pytorch-release repository and the runtime dependencies it needs, not the PyTorch wheel itself."
HOMEPAGE = "https://pytorch.org"
BUGTRACKER = "https://github.com/Freescale/meta-freescale-ml/issues"
SECTION = "devel/python"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://LICENSE;md5=9c57cfb31165de565a47b65b896391c2"

DEPENDS = "python3 python3-pip-native python3-wheel-native"

PV = "2.0.0"

PYTORCH_SRC ?= "git://github.com/nxp-imx/pytorch-release.git;protocol=https"
SRCBRANCH = "lf-6.12.34_2.1.0"
SRC_URI = "\
    ${PYTORCH_SRC};branch=${SRCBRANCH} \
"
SRCREV = "cc03fda98c2ef26db2f823eaba36ca96107eee23"

# Ships only the example script, not PyTorch itself
CVE_PRODUCT = "nxp:pytorch-release"

inherit python3native

do_install(){
    install -d ${D}${bindir}
    install -d ${D}${bindir}/${PN}/examples

    install -m 0555 ${S}/examples/* ${D}${bindir}/${PN}/examples
}

RDEPENDS:${PN} += "lcms libjpeg-turbo numactl openjpeg python3-core python3-future python3-numpy python3-pillow python3-typing-extensions"
