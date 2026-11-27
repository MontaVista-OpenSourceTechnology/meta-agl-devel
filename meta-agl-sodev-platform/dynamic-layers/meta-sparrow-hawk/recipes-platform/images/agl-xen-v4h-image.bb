#
# Sparrow Hawk base Xen dom0+domd image
#

# Use no-rootfs wks file since dom0 will be initramfs in FIT image
WKS_FILE = "agl-xen-bootpart-only.wks.in"
# Make boot partition large enough to handle potentially large dom0 initramfs in FIT image
BOOTPART_SIZE = "256"
WICVARS:append = " BOOTPART_SIZE"

inherit agl-xen-image

DOM0_INITRAMFS = "1"
DOM_FILES_DIR = "boot/dom"

# FIT image dependencies
DEPENDS += "u-boot-mkimage-native dtc-native"

FITIMAGE_CONF = "dom0-fitimage-config"
# Files used for the FIT image other than fit-image.its
FITIMAGE_CONF_EXTRA_FILES = "boot.cmd"

# Install FIT image into boot partition
IMAGE_BOOT_FILES = "fitImage"

XEN_DTB_NAME = "r8a779g3-sparrow-hawk-xen.dtb"

# NOTE:
# Done in Python to give some flexibility wrt the dom0 & domd image
# configuration, i.e. multiconfig and image names, and MACHINEs.
# There are still a couple of things that are maybe Sparrow Hawk specific
# (e.g. firmware install) that need to be considered further before making
# this generically reusable.
python do_generate_fit_image() {
    import shutil
    import subprocess

    # Set up FIT image work directory
    workdir = d.getVar('WORKDIR')
    fitdir = os.path.join(workdir, 'build-fitimage')
    if os.path.isdir(fitdir):
        shutil.rmtree(fitdir)
    bb.utils.mkdirhier(fitdir)

    # Kernel and initramfs come from dom0 build
    dom0 = d.getVar('DOM0_IMAGE')
    if not dom0:
        bb.fatal('DOM0_IMAGE not defined')
    dom0_mc = ''
    dom0_image = dom0
    if ':' in dom0:
        (dom0_mc, dom0_image) = dom0.split(':')
    tmpdir_dom0 = os.path.join(d.getVar('TOPDIR'), 'tmp')
    machine = d.getVar('MACHINE')
    dom0_machine = machine
    if dom0_mc:
        tmpdir_dom0 += '-' + dom0_mc
    dom0_image_machine = d.getVar('DOM_MACHINE_' + dom0_image) or ''
    if dom0_image_machine:
        dom0_machine = dom0_image_machine
    else:
        bb.note('DOM_MACHINE_%s not defined, assuming dom0 MACHINE=%s' % (dom0_image, machine))
    deploydir_dom0 = os.path.join(tmpdir_dom0, 'deploy', 'images', dom0_machine)
    # Link kernel
    kernel = d.getVar('KERNEL_IMAGETYPE')
    os.symlink(os.path.join(deploydir_dom0, kernel), os.path.join(fitdir, kernel))
    # Link modified initramfs image from DEPLOY_DIR_IMAGE
    image_suffix = d.getVar('IMAGE_NAME_SUFFIX') + '.cpio.gz'
    os.symlink(os.path.join(d.getVar('DEPLOY_DIR_IMAGE'), dom0_image + '-' + dom0_machine + image_suffix), os.path.join(fitdir, 'uInitramfs'))

    # Link Xen binary and policy
    deploydir = d.getVar('DEPLOY_DIR_IMAGE')
    os.symlink(os.path.join(deploydir, 'xen-' + machine), os.path.join(fitdir, 'xen'))
    os.symlink(os.path.join(deploydir, 'xenpolicy-' + machine), os.path.join(fitdir, 'xenpolicy'))

    # devicetree and firmware come from domd build
    domd = d.getVar('DOMD_IMAGE')
    if not domd:
        bb.fatal('DOMD_IMAGE not defined')
    domd_mc = ''
    domd_image = domd
    if ':' in domd:
        (domd_mc, domd_image) = domd.split(':')
    tmpdir_domd = os.path.join(d.getVar('TOPDIR'), 'tmp')
    domd_machine = machine
    if domd_mc:
        tmpdir_domd += '-' + domd_mc
    domd_image_machine = d.getVar('DOM_MACHINE_' + domd_image) or ''
    if domd_image_machine:
        domd_machine = domd_image_machine
    else:
        bb.note('DOM_MACHINE_%s not defined, assuming domd MACHINE=%s' % (domd_image, machine))
    deploydir_domd = os.path.join(tmpdir_domd, 'deploy', 'images', domd_machine)
    # Link devicetree
    xen_dtb = d.getVar('XEN_DTB_NAME') or ''
    if not xen_dtb:
        bb.fatal('XEN_DTB_NAME not defined')
    os.symlink(os.path.join(deploydir_domd, xen_dtb), os.path.join(fitdir, 'xen.dtb'))
    # Link a-t-f firmware
    firmware = 'bl31-' + domd_machine + '.bin'
    os.symlink(os.path.join(deploydir_domd, firmware), os.path.join(fitdir, 'bl31.bin'))

    # Copy in FIT image configuration file(s)
    fitfiles = ' '.join(['fit-image.its', (d.getVar('FITIMAGE_CONF_EXTRA_FILES') or '')])
    fitconf = d.getVar('FITIMAGE_CONF')
    if not fitconf:
        bb.fatal('FITIMAGE_CONF not defined')
    for f in fitfiles.split():
        shutil.copy(os.path.join(deploydir, fitconf, f), os.path.join(fitdir, f))

    # Build FIT image
    # mkimage only reads files from the current directory, so chdir to the work
    # dir, then back to avoid a warning.
    cwd = os.getcwd()
    os.chdir(fitdir)
    cmd = 'mkimage -f fit-image.its fitImage'
    subprocess.check_call(cmd, shell=True)
    os.chdir(cwd)
    shutil.copy(os.path.join(fitdir, 'fitImage'), os.path.join(deploydir, 'fitImage'))
}

addtask do_generate_fit_image after do_dom0_install_dom_files before do_image_wic

do_generate_fit_image[depends] += "${FITIMAGE_CONF}:do_deploy"
# These likely need to be generated with Python if this is made more generic
do_generate_fit_image[mcdepends] += "mc::agl-xen-domd:virtual/kernel:do_deploy mc::agl-xen-domd:arm-trusted-firmware:do_deploy"

#
# User configurable portions below
#

DOM0_IMAGE = "agl-xen-dom0:agl-xen-dom0-minimal-initramfs"

# It might make sense to globally define a DOM0_MACHINE similar to DOMU_MACHINE
DOM_MACHINE_agl-xen-dom0-minimal-initramfs ?= "virtio-aarch64"

DOMD_IMAGE = "agl-xen-domd:agl-xen-domd-minimal"
DOM_LABEL_agl-xen-domd-minimal = "domd-rootfs"
# NOTE: The devicetree overlays are needed since they are potentially
#       used to create a final dtb for the domd in the dom0.
DOM_EXTRA_FILES_agl-xen-domd-minimal = " \
    r8a779g3-sparrow-hawk-domd.dtb \
    r8a779g3-sparrow-hawk-camera-j1-imx219.dtbo \
    r8a779g3-sparrow-hawk-camera-j2-imx219.dtbo \
    r8a779g3-sparrow-hawk-camera-j1-imx462.dtbo \
    r8a779g3-sparrow-hawk-camera-j2-imx462.dtbo \
    r8a779g3-sparrow-hawk-camera-j1-imx708.dtbo \
    r8a779g3-sparrow-hawk-camera-j2-imx708.dtbo \
    r8a779g3-sparrow-hawk-fan-pwm.dtbo \
    r8a779g3-sparrow-hawk-fan-argon40.dtbo \
    r8a779g3-sparrow-hawk-rpi-display-2-5in.dtbo \
    r8a779g3-sparrow-hawk-rpi-display-2-7in.dtbo \
    r8a779g3-sparrow-hawk-ws-display-13in.dtbo \
    r8a779g3-sparrow-hawk-olimex-dsi-hdmi.dtbo \
    initramfs-image-sparrow-hawk.rootfs.cpio.gz \
"

do_rootfs[mcdepends] += "mc::agl-xen-domd:initramfs-image:do_image_complete"

# DOMU_IMAGES = "" by default, can be set in derived images
