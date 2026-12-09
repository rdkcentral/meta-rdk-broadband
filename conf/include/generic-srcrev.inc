# For custom build verification in sprint:
#     Update SRCREV_pn of specific component in this .inc file
#         Example: SRCREV_pn-ccsp-adv-security = "1234abcd"
#     and mention 'nobranch=1' for the same component in generic-branch.inc
# (or)
#     Update feature branch for specific component in generic-branch.inc
#         Example: BRANCH_ccsp_adv_security = "branch=feature/RDKB-12345"

#######################################################################
# Below mentioned SRCREV is not applicable for sprint builds
#######################################################################
SRCREV_ccsp_adv_security = "30bb63c6b571db71ef70d99d0ca65cab3787f3a9"
SRCREV_ccsp_cm_agent = "7fdd3ca9a11d58e7a0ae44a1c207f293f43709e5"
SRCREV_ccsp_common_library = "3e424d47142c9568fa03ee120290ab77e16d8e2a"
SRCREV_ccsp_cr = "a273737cf6a78bcd5c3dd2b95ae4cd1390ff29ff"
SRCREV_ccsp_dmcli = "dab6771a738edd302d1627a53562aae5187cc1b4"
SRCREV_ccsp_eth_agent = "01a6699155131d84b46ac86d82120f6d31f9bad1"
SRCREV_ccsp_gwprovapp = "27246f281ee85a94a68c7b11c4ab099ac1c8c38b"
SRCREV_ccsp_gwprovapp_ethwan = "5133ed4745360a13261225eb244f04e647ccc2f0"
SRCREV_ccsp_home_security = "1685fabcb18a549514740facc22499cdca59d5bf"
SRCREV_ccsp_hotspot = "f7b43a7dc4e00a5dd8917705c0bf9c058e0d2644"
SRCREV_ccsp_hotspot_kmod = "2bc70e75caa2c4adea65e8122ea41276d514a95f"
SRCREV_ccsp_lm_lite = "3ee276651165d691122070d53ef7537ca7bc657f"
SRCREV_ccsp_misc = "842676e0540098545347064fe313b3c7b34cf7e9"
SRCREV_ccsp_moca = "b6f028b9fc183bf3f3e84163f3012eb7598ef25a"
SRCREV_ccsp_mta_agent = "1df4bc1e04a5c87c341161b3c1df185b8490604c"
SRCREV_ccsp_p_and_m = "7940539f0ebc6fad5b86fc1fe3f987454181007f"
SRCREV_ccsp_psm = "c9e0a1f41a1d76cce3bd9781d017b280e6680860"
SRCREV_ccsp_snmp_pa = "8edcd9d613e2be7e95cd5a4d3e32c8903ec5e69a"
SRCREV_ccsp_tr069_pa = "abd750e9f983952dd24cd52a19f317362253ad33"
SRCREV_ccsp_webui_bci_jst = "6c895cd5612b267cecf505ab353678dbaa77f919"
SRCREV_ccsp_webui_bci_php = "6c895cd5612b267cecf505ab353678dbaa77f919"
SRCREV_ccsp_webui_jst = "7399f53da7b1743e9a77d4d31d57cd13ef830033"
SRCREV_ccsp_webui_php = "7399f53da7b1743e9a77d4d31d57cd13ef830033"
SRCREV_ccsp_xconf = "4ad2bb6e3415c8fb8a293869a768bac777a9c1fa"
SRCREV_ccsp_xdns = "431cb14d53e7aaf0f6ae291084cf1165b0637dea"
SRCREV_core_net_lib = "f97cbca860c5195854a0a7ac7cd58ce809d0a151"
SRCREV_halinterface = "56bb2bde5e702d45dac2ddca7e1711d6bc2e834a"
SRCREV_hardware_abstraction_layer = "543b1edb7bfadf331347329bd54a811c0a4ee09d"
SRCREV_harvester = "cca758d76e0d683e806a8585847145bfc358577e"
SRCREV_json_hal_lib = "f25aa7981cd33a1aa7773e4079bb6f071bfa9bce"
SRCREV_jst = "3b48c7bc901742f36a9cdf210eeaa6048d02ce9c"
SRCREV_lanmanager = "aa42d810ce60c80071eefbc9347e528f5f4589af"
SRCREV_notify_comp = "0285bfcb0879352f875f02ef9596417b859d5787"
SRCREV_ovs_agent = "4805e783866720a9e11d37c37f916eed9f24e835"
SRCREV_powermgr = "6ae00b767f01e59e616459f3bf15c5a1c04855d9"
SRCREV_rdk_fwupgrade_manager = "6f6f2770842651c0fa86108d160b4f11eafd5d42"
SRCREV_rdk_cellularmanager = "b22775eb119e26f0997eda2ed4189f3a0f2ba814"
SRCREV_start_parodus = "9581bdf7c291f51f993dbee46ba0bb266b493b0e"
SRCREV_test_and_diagnostic = "52a9440dd7f508ff637aafeee01a2830b5bc67c9"
SRCREV_utopia = "9015752361d85f7f7b80812c80845331d2cfc8f1"
SRCREV_sysint-broadband = "907219e49640d9719ddd9fa58a76484bf5c46606"
SRCREV_ccsp-dhcp-mgr = "ce9602ad54434bf8d277e933401935d50acf3423"
SRCREV_parodus2ccsp = "9094d28c92c3fb47f9b9434b28d2d88fb2a9ff0b"
SRCREV_parodus2ccsp_phase1 = "d26d16eb4a85348404259178a48bfcdc49830463"
SRCREV_mqttcm = "284aa564217af913d1af6461afea883c50e18728"

def srcrev_for_branch(d, default_rev):
    branch = d.getVar('PROJECT_BRANCH', True) or ''
    distro_features = d.getVar('DISTRO_FEATURES', True) or ''

    if 'custom_branch_verification' in distro_features:
        return '${AUTOREV}'
    if 'sprint' in branch:
        return '${AUTOREV}'
    return default_rev

def parodus2ccsp_srcrev(d):
    distro_features = d.getVar('DISTRO_FEATURES', True) or ''
    if 'webconfig_phase1' in distro_features:
        return srcrev_for_branch(d, d.getVar('SRCREV_parodus2ccsp_phase1', True))
    return srcrev_for_branch(d, d.getVar('SRCREV_parodus2ccsp', True))

#######################################################################
# Update SRCREV_pn here for custom build verification in sprint
#######################################################################
SRCREV_pn-ccsp-adv-security = "${@srcrev_for_branch(d, '${SRCREV_ccsp_adv_security}')}"
SRCREV_pn-ccsp-cm-agent = "${@srcrev_for_branch(d, '${SRCREV_ccsp_cm_agent}')}"
SRCREV_pn-ccsp-common-library = "${@srcrev_for_branch(d, '${SRCREV_ccsp_common_library}')}"
SRCREV_pn-ccsp-common-library-native = "${SRCREV_pn-ccsp-common-library}"
SRCREV_pn-ccsp-cr = "${@srcrev_for_branch(d, '${SRCREV_ccsp_cr}')}"
SRCREV_pn-ccsp-dmcli = "${@srcrev_for_branch(d, '${SRCREV_ccsp_dmcli}')}"
SRCREV_pn-ccsp-eth-agent = "${@srcrev_for_branch(d, '${SRCREV_ccsp_eth_agent}')}"
SRCREV_pn-ccsp-gwprovapp = "${@srcrev_for_branch(d, '${SRCREV_ccsp_gwprovapp}')}"
SRCREV_pn-ccsp-gwprovapp-ethwan = "${@srcrev_for_branch(d, '${SRCREV_ccsp_gwprovapp_ethwan}')}"
SRCREV_pn-ccsp-home-security = "${@srcrev_for_branch(d, '${SRCREV_ccsp_home_security}')}"
SRCREV_pn-ccsp-hotspot = "${@srcrev_for_branch(d, '${SRCREV_ccsp_hotspot}')}"
SRCREV_pn-ccsp-hotspot-kmod = "${@srcrev_for_branch(d, '${SRCREV_ccsp_hotspot_kmod}')}"
SRCREV_pn-ccsp-lm-lite = "${@srcrev_for_branch(d, '${SRCREV_ccsp_lm_lite}')}"
SRCREV_pn-ccsp-misc = "${@srcrev_for_branch(d, '${SRCREV_ccsp_misc}')}"
SRCREV_pn-ccsp-moca = "${@srcrev_for_branch(d, '${SRCREV_ccsp_moca}')}"
SRCREV_pn-ccsp-mta-agent = "${@srcrev_for_branch(d, '${SRCREV_ccsp_mta_agent}')}"
SRCREV_pn-ccsp-p-and-m = "${@srcrev_for_branch(d, '${SRCREV_ccsp_p_and_m}')}"
SRCREV_CcspPsm_pn-ccsp-psm = "${@srcrev_for_branch(d, '${SRCREV_ccsp_psm}')}"
SRCREV_pn-ccsp-snmp-pa = "${@srcrev_for_branch(d, '${SRCREV_ccsp_snmp_pa}')}"
SRCREV_pn-ccsp-tr069-pa = "${@srcrev_for_branch(d, '${SRCREV_ccsp_tr069_pa}')}"
SRCREV_pn-ccsp-webui-bci-jst = "${@srcrev_for_branch(d, '${SRCREV_ccsp_webui_bci_jst}')}"
SRCREV_pn-ccsp-webui-bci-php = "${@srcrev_for_branch(d, '${SRCREV_ccsp_webui_bci_php}')}"
SRCREV_pn-ccsp-webui-jst = "${@srcrev_for_branch(d, '${SRCREV_ccsp_webui_jst}')}"
SRCREV_pn-ccsp-webui-php = "${@srcrev_for_branch(d, '${SRCREV_ccsp_webui_php}')}"
SRCREV_pn-ccsp-xconf = "${@srcrev_for_branch(d, '${SRCREV_ccsp_xconf}')}"
SRCREV_pn-ccsp-xdns = "${@srcrev_for_branch(d, '${SRCREV_ccsp_xdns}')}"
SRCREV_pn-core-net-lib = "${@srcrev_for_branch(d, '${SRCREV_core_net_lib}')}"
SRCREV_pn-halinterface = "${@srcrev_for_branch(d, '${SRCREV_halinterface}')}"
SRCREV_bridgeutilhal_pn-hal-bridgeutil = "${@srcrev_for_branch(d, '${SRCREV_hardware_abstraction_layer}')}"
SRCREV_cmhal_pn-hal-cm-generic = "${@srcrev_for_branch(d, '${SRCREV_hardware_abstraction_layer}')}"
SRCREV_dhcpv4hal_pn-hal-dhcpv4c-generic = "${@srcrev_for_branch(d, '${SRCREV_hardware_abstraction_layer}')}"
SRCREV_eponhal_pn-hal-epon-generic = "${@srcrev_for_branch(d, '${SRCREV_hardware_abstraction_layer}')}"
SRCREV_ethswhal_pn-hal-ethsw-generic = "${@srcrev_for_branch(d, '${SRCREV_hardware_abstraction_layer}')}"
SRCREV_firewallhal_pn-hal-firewall-generic = "${@srcrev_for_branch(d, '${SRCREV_hardware_abstraction_layer}')}"
SRCREV_mocahal_pn-hal-moca-generic = "${@srcrev_for_branch(d, '${SRCREV_hardware_abstraction_layer}')}"
SRCREV_msomgmthal_pn-hal-mso-mgmt-generic = "${@srcrev_for_branch(d, '${SRCREV_hardware_abstraction_layer}')}"
SRCREV_mtahal_pn-hal-mta-generic = "${@srcrev_for_branch(d, '${SRCREV_hardware_abstraction_layer}')}"
SRCREV_platformhal_pn-hal-platform-generic = "${@srcrev_for_branch(d, '${SRCREV_hardware_abstraction_layer}')}"
SRCREV_vlanhal_pn-hal-vlan-generic = "${@srcrev_for_branch(d, '${SRCREV_hardware_abstraction_layer}')}"
SRCREV_wifihal_pn-hal-wifi-generic = "${@srcrev_for_branch(d, '${SRCREV_hardware_abstraction_layer}')}"
SRCREV_pn-harvester = "${@srcrev_for_branch(d, '${SRCREV_harvester}')}"
SRCREV_pn-json-hal-lib = "${@srcrev_for_branch(d, '${SRCREV_json_hal_lib}')}"
SRCREV_pn-jst = "${@srcrev_for_branch(d, '${SRCREV_jst}')}"
SRCREV_pn-lanmanager = "${@srcrev_for_branch(d, '${SRCREV_lanmanager}')}"
SRCREV_pn-notify-comp = "${@srcrev_for_branch(d, '${SRCREV_notify_comp}')}"
SRCREV_pn-ovs-agent = "${@srcrev_for_branch(d, '${SRCREV_ovs_agent}')}"
SRCREV_pn-powermgr = "${@srcrev_for_branch(d, '${SRCREV_powermgr}')}"
SRCREV_pn-rdk-fwupgrade-manager = "${@srcrev_for_branch(d, '${SRCREV_rdk_fwupgrade_manager}')}"
SRCREV_pn-rdk-cellularmanager = "${@srcrev_for_branch(d, '${SRCREV_rdk_cellularmanager}')}"
SRCREV_pn-start-parodus = "${@srcrev_for_branch(d, '${SRCREV_start_parodus}')}"
SRCREV_pn-test-and-diagnostic = "${@srcrev_for_branch(d, '${SRCREV_test_and_diagnostic}')}"
SRCREV_pn-utopia = "${@srcrev_for_branch(d, '${SRCREV_utopia}')}"
SRCREV_pn-ccsp-dhcp-mgr = "${@srcrev_for_branch(d, '${SRCREV_ccsp-dhcp-mgr}')}"
SRCREV_sysintbroadband_pn-sysint-broadband = "${@srcrev_for_branch(d, '${SRCREV_sysint-broadband}')}"
SRCREV_pn-parodus2ccsp = "${@parodus2ccsp_srcrev(d)}"
SRCREV_pn-mqttcm = "${@srcrev_for_branch(d, '${SRCREV_mqttcm}')}"
