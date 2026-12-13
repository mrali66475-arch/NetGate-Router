package com.example.data

import com.example.model.RouterBrandGuide
import com.example.model.RouterDefaultCredential
import java.security.SecureRandom

object RouterDirectoryRepository {

    private val secureRandom = SecureRandom()

    val commonGatewayPresets = listOf(
        "http://192.168.100.1",
        "http://192.168.1.1",
        "http://192.168.0.1",
        "http://192.168.8.1",
        "http://192.168.178.1",
        "http://10.0.0.1",
        "http://tplinkwifi.net",
        "http://routerlogin.net",
        "http://router.asus.com",
        "http://fritz.box",
        "http://tendawifi.com"
    )

    val defaultCredentials: List<RouterDefaultCredential> = listOf(
        RouterDefaultCredential(
            id = "huawei_ont",
            brand = "Huawei (Fiber ONT)",
            commonModels = "HG8245H, HG8145V5, EG8141A5",
            gatewayUrl = "http://192.168.100.1",
            username = "root / telecomadmin",
            password = "admin / admintelecom",
            setupNotesEn = "Standard GPON fiber gateway default. Check sticker on router base for unit-specific key.",
            setupNotesUr = "Fiber ONT router ka default login. Agar yeh kaam na kare to router ke neeche sticker dekhein."
        ),
        RouterDefaultCredential(
            id = "tplink",
            brand = "TP-Link",
            commonModels = "Archer AX55, Archer C6, TL-WR840N",
            gatewayUrl = "http://tplinkwifi.net",
            username = "admin",
            password = "admin (or setup password)",
            setupNotesEn = "Also reachable at http://192.168.0.1 or http://192.168.1.1 when connected to router Wi-Fi.",
            setupNotesUr = "Wi-Fi connect karke http://tplinkwifi.net ya http://192.168.0.1 par login karein."
        ),
        RouterDefaultCredential(
            id = "tenda",
            brand = "Tenda",
            commonModels = "F3, AC10, RX2 Pro, N301",
            gatewayUrl = "http://tendawifi.com",
            username = "admin (or none on new models)",
            password = "admin (or user-created)",
            setupNotesEn = "Also accessible via http://192.168.0.1. Newer AC models only ask for a password.",
            setupNotesUr = "http://tendawifi.com ya http://192.168.0.1 se kholein. Naye models mein sirf password dalna hota hai."
        ),
        RouterDefaultCredential(
            id = "ptcl",
            brand = "PTCL (VDSL / Fiber ONT)",
            commonModels = "HG8245W5, AN5506, DSL-2750U",
            gatewayUrl = "http://192.168.100.1",
            username = "admin / root",
            password = "Last 5-8 digits of Wi-Fi key / admin",
            setupNotesEn = "PTCL Fiber ONTs usually use 192.168.100.1; older ADSL modems use 192.168.1.1.",
            setupNotesUr = "PTCL Fiber par 192.168.100.1 aur purane DSL modem par 192.168.1.1 use hota hai. Password aksar sticker par likha hota hai."
        ),
        RouterDefaultCredential(
            id = "netgear",
            brand = "Netgear",
            commonModels = "Nighthawk RAX50, R7000, Orbi",
            gatewayUrl = "http://routerlogin.net",
            username = "admin",
            password = "password",
            setupNotesEn = "Accessible at http://routerlogin.net or http://192.168.1.1 on Netgear LAN.",
            setupNotesUr = "Netgear portal http://routerlogin.net ya http://192.168.1.1 par khulta hai."
        ),
        RouterDefaultCredential(
            id = "asus",
            brand = "ASUS",
            commonModels = "RT-AX58U, RT-AC68U, ZenWiFi",
            gatewayUrl = "http://router.asus.com",
            username = "admin",
            password = "admin",
            setupNotesEn = "Also reachable at http://192.168.1.1 or http://192.168.50.1.",
            setupNotesUr = "http://router.asus.com ya http://192.168.1.1 par kholein."
        ),
        RouterDefaultCredential(
            id = "linksys",
            brand = "Linksys",
            commonModels = "Velop, EA7500, WRT3200ACM",
            gatewayUrl = "http://192.168.1.1",
            username = "(blank) or admin",
            password = "admin",
            setupNotesEn = "Velop mesh systems use the recovery key printed beneath the primary node.",
            setupNotesUr = "Linksys Velop mein primary node ke neeche likhi recovery key use hoti hai."
        ),
        RouterDefaultCredential(
            id = "dlink",
            brand = "D-Link",
            commonModels = "DIR-825, DIR-X1560, EXO",
            gatewayUrl = "http://192.168.0.1",
            username = "admin",
            password = "(blank) or printed PIN",
            setupNotesEn = "Newer EXO routers print a unique device admin password on the rear label.",
            setupNotesUr = "D-Link ke naye routers par pichle sticker par alag admin password hota hai."
        ),
        RouterDefaultCredential(
            id = "zte",
            brand = "ZTE",
            commonModels = "F670L, F660, H298A",
            gatewayUrl = "http://192.168.1.1",
            username = "admin / user",
            password = "admin / user",
            setupNotesEn = "Common ISP fiber gateway; some ISPs configure 192.168.100.1.",
            setupNotesUr = "ZTE fiber router 192.168.1.1 ya 192.168.100.1 par khulta hai."
        ),
        RouterDefaultCredential(
            id = "mikrotik",
            brand = "MikroTik",
            commonModels = "hAP ac2, RB4011, Chateau",
            gatewayUrl = "http://192.168.88.1",
            username = "admin",
            password = "(blank or sticker)",
            setupNotesEn = "RouterOS WebFig interface at 192.168.88.1.",
            setupNotesUr = "MikroTik WebFig portal http://192.168.88.1 par khulta hai."
        ),
        RouterDefaultCredential(
            id = "fritzbox",
            brand = "AVM Fritz!Box",
            commonModels = "7590, 7530, 5590 Fiber",
            gatewayUrl = "http://fritz.box",
            username = "(select user)",
            password = "Printed Fritz!Box password",
            setupNotesEn = "European standard gateway at http://fritz.box or http://192.168.178.1.",
            setupNotesUr = "Fritz!Box router http://fritz.box ya http://192.168.178.1 par khulta hai."
        )
    )

    val brandGuides: List<RouterBrandGuide> = listOf(
        RouterBrandGuide(
            brandId = "tplink",
            brandName = "TP-Link",
            defaultUrl = "http://tplinkwifi.net",
            wifiStepsEn = listOf(
                "Sign in at tplinkwifi.net or 192.168.0.1.",
                "Go to Wireless → Wireless Settings (2.4GHz / 5GHz).",
                "Update Network Name (SSID) and choose WPA2/WPA3-Personal.",
                "Enter a strong 12+ character password and tap Save."
            ),
            wifiStepsUr = listOf(
                "tplinkwifi.net ya 192.168.0.1 par login karein.",
                "Wireless → Wireless Settings (2.4GHz / 5GHz) mein jayein.",
                "Network Name (SSID) aur WPA2/WPA3 password likhein.",
                "Save dabayein — naya Wi-Fi password foran lag jayega."
            ),
            macFilterStepsEn = listOf(
                "Copy the device's IP or MAC from the Tools → Connected Devices Scanner.",
                "In TP-Link admin, open Advanced → Security → Access Control (or Parental Controls).",
                "Enable Access Control, select Blacklist Mode, and tap Add.",
                "Paste the MAC address to block or remove it from the list to unblock."
            ),
            macFilterStepsUr = listOf(
                "Tools → Connected Devices se device ka IP/MAC copy karein.",
                "TP-Link mein Advanced → Security → Access Control (ya Parental Controls) kholein.",
                "Access Control ON karke Blacklist Mode chunein aur Add dabayein.",
                "MAC address paste karke Save karein (unblock karne ke liye list se delete karein)."
            ),
            lanPortStepsEn = listOf(
                "Open Advanced → Network → LAN / IPTV.",
                "Check port binding or Bridge/LAN port status for LAN1–LAN4.",
                "Ensure ports aren't locked to IPTV VLAN if you need internet on all ports."
            ),
            lanPortStepsUr = listOf(
                "Advanced → Network → LAN / IPTV section mein jayein.",
                "LAN1 se LAN4 tak ports ka status aur IPTV VLAN binding check karein.",
                "Internet chalane ke liye ports ko normal LAN mode par set karke Save karein."
            ),
            dhcpStepsEn = listOf(
                "Open Advanced → Network → DHCP Server.",
                "Primary Router: Keep DHCP Server ON (e.g. 192.168.0.100 – .199).",
                "Secondary Extender (LAN-to-LAN): Turn DHCP Server OFF and set a unique LAN IP (e.g. 192.168.0.2)."
            ),
            dhcpStepsUr = listOf(
                "Advanced → Network → DHCP Server kholein.",
                "Main Router ke liye DHCP Server ON rakhein.",
                "Agar doosra router LAN-to-LAN extender bana rahe hain to DHCP OFF karke IP 192.168.0.2 rakhein."
            )
        ),
        RouterBrandGuide(
            brandId = "huawei",
            brandName = "Huawei (ONT / Fiber)",
            defaultUrl = "http://192.168.100.1",
            wifiStepsEn = listOf(
                "Open http://192.168.100.1 and sign in (check router sticker or telecomadmin).",
                "Go to WLAN → 2.4G Basic Network Settings (and 5G Basic Settings).",
                "Change SSID Name and WPA PreSharedKey (Password).",
                "Click Apply to save changes."
            ),
            wifiStepsUr = listOf(
                "http://192.168.100.1 kholein aur login karein (sticker password ya telecomadmin).",
                "WLAN → 2.4G Basic Network Settings (aur 5G) mein jayein.",
                "SSID Name (Wi-Fi naam) aur WPA PreSharedKey (Password) tabdeel karein.",
                "Neeche Apply button dabayein."
            ),
            macFilterStepsEn = listOf(
                "Copy the target device MAC from Tools → Connected Devices.",
                "Open Security → Wi-Fi MAC Filter Configuration (or MAC Filter).",
                "Enable MAC Filter, choose Blacklist mode, click New, paste the MAC, and Apply."
            ),
            macFilterStepsUr = listOf(
                "Tools → Connected Devices se device ka MAC copy karein.",
                "Security → Wi-Fi MAC Filter Configuration mein jayein.",
                "Enable karke Blacklist chunein, New par click karein, MAC paste karke Apply karein."
            ),
            lanPortStepsEn = listOf(
                "On Huawei GPON ONTs, LAN2–LAN4 are often disabled by default.",
                "Go to LAN → LAN Host / LAN Port Work Mode.",
                "Check boxes for LAN1, LAN2, LAN3, LAN4 (Layer 3 / Route mode) and click Apply."
            ),
            lanPortStepsUr = listOf(
                "Huawei fiber ONT mein aksar LAN2, LAN3, LAN4 band hote hain.",
                "LAN → LAN Port Work Mode mein jayein.",
                "LAN1, LAN2, LAN3, LAN4 sab par tick lagayein (Layer 3 / Route mode) aur Apply karein."
            ),
            dhcpStepsEn = listOf(
                "Go to LAN → DHCP Server Configuration.",
                "Keep 'Enable Primary DHCP Server' checked for main fiber gateway.",
                "Uncheck DHCP Server only if using the Huawei unit as a secondary access point."
            ),
            dhcpStepsUr = listOf(
                "LAN → DHCP Server Configuration kholein.",
                "Main router par Enable DHCP Server ON rakhein.",
                "Secondary Wi-Fi extender ke liye DHCP Server band (uncheck) karke Apply karein."
            )
        ),
        RouterBrandGuide(
            brandId = "ptcl",
            brandName = "PTCL (Fiber / VDSL)",
            defaultUrl = "http://192.168.100.1",
            wifiStepsEn = listOf(
                "Login at 192.168.100.1 (Fiber ONT) or 192.168.1.1 (DSL modem).",
                "Open Wireless / WLAN → Basic Settings.",
                "Change SSID and Security → WPA/WPA2 Passphrase, then click Apply/Save."
            ),
            wifiStepsUr = listOf(
                "PTCL Fiber ke liye 192.168.100.1 (ya DSL ke liye 192.168.1.1) kholein.",
                "Wireless / WLAN → Basic Settings mein jayein.",
                "Wi-Fi Naam (SSID) aur Security mein naya Password likh kar Apply/Save karein."
            ),
            macFilterStepsEn = listOf(
                "Go to Security → MAC Filter or Wireless → MAC Filter.",
                "Set Filter Mode to Deny / Blacklist.",
                "Add the copied MAC address and click Save/Apply."
            ),
            macFilterStepsUr = listOf(
                "Security → MAC Filter ya Wireless → MAC Filter kholein.",
                "Filter Mode ko Deny / Blacklist par set karein.",
                "Device ka MAC address Add karke Save/Apply dabayein."
            ),
            lanPortStepsEn = listOf(
                "In PTCL ONT settings, open LAN → Port Binding / LAN Port Mode.",
                "Enable LAN1–LAN4 for Internet/Route mode (untick IPTV binding if unused) and Save."
            ),
            lanPortStepsUr = listOf(
                "PTCL ONT mein LAN → Port Binding / LAN Port Mode kholein.",
                "LAN1 se LAN4 tak ports ko Internet/Route mode par ON karke Save karein."
            ),
            dhcpStepsEn = listOf(
                "Navigate to Advanced Setup → LAN → DHCP Server.",
                "Main PTCL gateway: Leave DHCP Enabled.",
                "Using PTCL router as secondary AP: Disable DHCP Server and change LAN IP to 192.168.1.2."
            ),
            dhcpStepsUr = listOf(
                "Advanced Setup → LAN → DHCP Server mein jayein.",
                "Main PTCL modem par DHCP Enabled rakhein.",
                "Agar extra router ke tor par lagana ho to DHCP Disable karke LAN IP 192.168.1.2 rakhein."
            )
        ),
        RouterBrandGuide(
            brandId = "tenda",
            brandName = "Tenda",
            defaultUrl = "http://tendawifi.com",
            wifiStepsEn = listOf(
                "Sign in at tendawifi.com or 192.168.0.1.",
                "Select WiFi Settings from the left menu.",
                "Edit WiFi Name and WiFi Password (WPA2-PSK), then click OK/Save."
            ),
            wifiStepsUr = listOf(
                "tendawifi.com ya 192.168.0.1 par login karein.",
                "Left menu se WiFi Settings kholein.",
                "WiFi Name aur WiFi Password badal kar Save karein."
            ),
            macFilterStepsEn = listOf(
                "Open Bandwidth Control or Attached Devices from the dashboard.",
                "Toggle the Block / Limit switch next to the unwanted device, or add its MAC under Parental Control → Blacklist."
            ),
            macFilterStepsUr = listOf(
                "Dashboard par Attached Devices ya Bandwidth Control kholein.",
                "Jis device ko rokna ho uske samne Block / Disable toggle dabayein ya Blacklist mein MAC dalein."
            ),
            lanPortStepsEn = listOf(
                "Tenda routers enable all LAN1–LAN3/4 ports automatically.",
                "Check Advanced → IPTV and turn IPTV OFF if a LAN port is reserved for TV."
            ),
            lanPortStepsUr = listOf(
                "Tenda mein LAN ports aam tor par ON hote hain.",
                "Agar koi port kaam na kare to Advanced → IPTV band (OFF) karein."
            ),
            dhcpStepsEn = listOf(
                "Go to System Settings → LAN Settings.",
                "Toggle DHCP Server ON for main router, or OFF when connecting via LAN port as an Access Point."
            ),
            dhcpStepsUr = listOf(
                "System Settings → LAN Settings mein jayein.",
                "Main router par DHCP ON rakhein, aur Access Point / Extender mode mein DHCP OFF karein."
            )
        ),
        RouterBrandGuide(
            brandId = "netgear",
            brandName = "Netgear",
            defaultUrl = "http://routerlogin.net",
            wifiStepsEn = listOf(
                "Open routerlogin.net or 192.168.1.1.",
                "Select Wireless under BASIC tab.",
                "Update Name (SSID) and Passphrase for 2.4GHz and 5GHz, then click Apply."
            ),
            wifiStepsUr = listOf(
                "routerlogin.net ya 192.168.1.1 kholein.",
                "BASIC tab mein Wireless par click karein.",
                "SSID aur Passphrase (Password) tabdeel karke Apply karein."
            ),
            macFilterStepsEn = listOf(
                "Go to ADVANCED → Security → Access Control.",
                "Turn on Access Control, select Block all new devices or Block specific devices from Attached Devices."
            ),
            macFilterStepsUr = listOf(
                "ADVANCED → Security → Access Control mein jayein.",
                "Access Control ON karke Attached Devices se kisi bhi device ko Block ya Allow karein."
            ),
            lanPortStepsEn = listOf(
                "Open ADVANCED → Advanced Setup → VLAN / Bridge Group.",
                "Verify LAN ports 1–4 are not assigned to a separate IPTV VLAN."
            ),
            lanPortStepsUr = listOf(
                "ADVANCED → Advanced Setup → VLAN / Bridge Group check karein ke LAN ports kisi alag VLAN mein band na hon."
            ),
            dhcpStepsEn = listOf(
                "Go to ADVANCED → Setup → LAN Setup.",
                "Check 'Use Router as DHCP Server' for main router, or uncheck for secondary AP mode."
            ),
            dhcpStepsUr = listOf(
                "ADVANCED → Setup → LAN Setup kholein.",
                "Main router ke liye DHCP Server tick rakhein; secondary router ke liye untick karein."
            )
        ),
        RouterBrandGuide(
            brandId = "asus",
            brandName = "ASUS",
            defaultUrl = "http://router.asus.com",
            wifiStepsEn = listOf(
                "Login at router.asus.com or 192.168.1.1.",
                "Click Wireless → General.",
                "Set SSID, Authentication Method (WPA2/WPA3-Personal), and WPA Pre-Shared Key, then Apply."
            ),
            wifiStepsUr = listOf(
                "router.asus.com ya 192.168.1.1 par login karein.",
                "Wireless → General mein jayein.",
                "SSID aur WPA Pre-Shared Key likh kar Apply karein."
            ),
            macFilterStepsEn = listOf(
                "Open Wireless → Wireless MAC Filter.",
                "Enable MAC Filter, set Mode to Reject, add the device MAC, and click Apply."
            ),
            macFilterStepsUr = listOf(
                "Wireless → Wireless MAC Filter kholein.",
                "MAC Filter ON karke Mode ko Reject par rakhein aur MAC address add karein."
            ),
            lanPortStepsEn = listOf(
                "Go to LAN → IPTV.",
                "Set Select ISP Profile to None so all LAN1–LAN4 ports carry standard internet."
            ),
            lanPortStepsUr = listOf(
                "LAN → IPTV mein ISP Profile ko None karein taake LAN1–LAN4 sab internet chalayein."
            ),
            dhcpStepsEn = listOf(
                "Open LAN → DHCP Server.",
                "Set 'Enable the DHCP Server' to Yes (main router) or No (secondary LAN-to-LAN AP)."
            ),
            dhcpStepsUr = listOf(
                "LAN → DHCP Server mein Yes (Main Router) ya No (Secondary Extender) select karke Apply karein."
            )
        ),
        RouterBrandGuide(
            brandId = "linksys",
            brandName = "Linksys",
            defaultUrl = "http://192.168.1.1",
            wifiStepsEn = listOf(
                "Open http://192.168.1.1 and sign in.",
                "Select Wi-Fi Settings under Router Settings.",
                "Update Network Name and Password for 2.4GHz / 5GHz and tap Apply."
            ),
            wifiStepsUr = listOf(
                "http://192.168.1.1 par login karein.",
                "Router Settings → Wi-Fi Settings kholein.",
                "Wi-Fi Naam aur Password badal kar Apply karein."
            ),
            macFilterStepsEn = listOf(
                "Open Wi-Fi Settings → MAC Filtering (or Connectivity / Parental Controls).",
                "Enable MAC Filters, choose Deny access, add MAC address, and Save."
            ),
            macFilterStepsUr = listOf(
                "Wi-Fi Settings → MAC Filtering mein Deny access chunein aur device MAC add karein."
            ),
            lanPortStepsEn = listOf(
                "Check Connectivity → VLAN; ensure Ethernet LAN ports 1–4 are in the default LAN group."
            ),
            lanPortStepsUr = listOf(
                "Connectivity → VLAN mein check karein ke LAN ports default LAN group par hain."
            ),
            dhcpStepsEn = listOf(
                "Go to Connectivity → Local Network → DHCP Server.",
                "Toggle ON for primary router or OFF for bridge/AP mode."
            ),
            dhcpStepsUr = listOf(
                "Connectivity → Local Network → DHCP Server mein ON (main) ya OFF (extender) karein."
            )
        ),
        RouterBrandGuide(
            brandId = "dlink",
            brandName = "D-Link",
            defaultUrl = "http://192.168.0.1",
            wifiStepsEn = listOf(
                "Sign in at http://192.168.0.1.",
                "Go to Settings → Wireless.",
                "Change Wi-Fi Name (SSID) and Password, then click Save."
            ),
            wifiStepsUr = listOf(
                "http://192.168.0.1 par login karein.",
                "Settings → Wireless mein Wi-Fi Naam aur Password badal kar Save karein."
            ),
            macFilterStepsEn = listOf(
                "Open Management / Features → Website & MAC Filter (or Connected Clients).",
                "Toggle block on the device or add MAC to Blacklist."
            ),
            macFilterStepsUr = listOf(
                "Connected Clients ya Features → MAC Filter mein ja kar device ko Blacklist karein."
            ),
            lanPortStepsEn = listOf(
                "Go to Features → VLAN / IPTV and disable port isolation or IPTV port lock."
            ),
            lanPortStepsUr = listOf(
                "Features → VLAN / IPTV mein port lock OFF karein taake sab LAN ports chalein."
            ),
            dhcpStepsEn = listOf(
                "Open Settings → Network → DHCP Server.",
                "Enable for primary router, Disable for secondary access point."
            ),
            dhcpStepsUr = listOf(
                "Settings → Network → DHCP Server mein Main ke liye Enable aur Extender ke liye Disable karein."
            )
        ),
        RouterBrandGuide(
            brandId = "zte",
            brandName = "ZTE",
            defaultUrl = "http://192.168.1.1",
            wifiStepsEn = listOf(
                "Open http://192.168.1.1 (or 192.168.100.1) and login.",
                "Go to Local Network → WLAN → WLAN Basic / SSID Settings.",
                "Update SSID Name and WPA Passphrase, then click Apply."
            ),
            wifiStepsUr = listOf(
                "http://192.168.1.1 (ya 192.168.100.1) kholein.",
                "Local Network → WLAN → SSID Settings mein Naam aur Password badal kar Apply karein."
            ),
            macFilterStepsEn = listOf(
                "Navigate to Internet / Local Network → Security → MAC Filter.",
                "Select Blacklist mode, add the device MAC, and Apply."
            ),
            macFilterStepsUr = listOf(
                "Local Network → Security → MAC Filter mein Blacklist select karke MAC add karein."
            ),
            lanPortStepsEn = listOf(
                "Go to Local Network → LAN → Port Binding / LAN Control.",
                "Enable LAN1–LAN4 and bind them to Internet WAN service."
            ),
            lanPortStepsUr = listOf(
                "Local Network → LAN → Port Binding mein LAN1–LAN4 ko Internet WAN ke saath ON karein."
            ),
            dhcpStepsEn = listOf(
                "Go to Local Network → LAN → DHCP Server.",
                "Keep ON for main fiber router, turn OFF for secondary extender."
            ),
            dhcpStepsUr = listOf(
                "Local Network → LAN → DHCP Server mein Main router ke liye ON aur Extender ke liye OFF karein."
            )
        ),
        RouterBrandGuide(
            brandId = "mikrotik",
            brandName = "MikroTik",
            defaultUrl = "http://192.168.88.1",
            wifiStepsEn = listOf(
                "Open WebFig at http://192.168.88.1.",
                "Go to Quick Set (or Wireless → Security Profiles).",
                "Update Network Name and Wi-Fi Password, then click Apply Configuration."
            ),
            wifiStepsUr = listOf(
                "http://192.168.88.1 par WebFig kholein.",
                "Quick Set mein Network Name aur Wi-Fi Password badal kar Apply Configuration dabayein."
            ),
            macFilterStepsEn = listOf(
                "Open Wireless → Access List → Add New.",
                "Enter MAC Address and uncheck 'Authenticate' to block the device."
            ),
            macFilterStepsUr = listOf(
                "Wireless → Access List → Add New mein MAC dalein aur Authenticate uncheck karke block karein."
            ),
            lanPortStepsEn = listOf(
                "Open Bridge → Ports (or Interfaces) and enable ether2–ether5 inside the main bridge."
            ),
            lanPortStepsUr = listOf(
                "Bridge → Ports mein ether2 se ether5 tak ports ko Enable karein."
            ),
            dhcpStepsEn = listOf(
                "Open IP → DHCP Server. Keep enabled on bridge for primary router; disable for switch/AP mode."
            ),
            dhcpStepsUr = listOf(
                "IP → DHCP Server mein Main router ke liye Enable aur AP/Switch mode ke liye Disable karein."
            )
        ),
        RouterBrandGuide(
            brandId = "fritzbox",
            brandName = "Fritz!Box",
            defaultUrl = "http://fritz.box",
            wifiStepsEn = listOf(
                "Sign in at http://fritz.box or http://192.168.178.1.",
                "Open Wi-Fi → Wi-Fi Network & Security.",
                "Update Wi-Fi Network Name and Network Key (WPA2/WPA3), then click Apply."
            ),
            wifiStepsUr = listOf(
                "http://fritz.box ya http://192.168.178.1 kholein.",
                "Wi-Fi → Wi-Fi Network & Security mein Naam aur Network Key tabdeel karke Apply karein."
            ),
            macFilterStepsEn = listOf(
                "Open Wi-Fi → Security → Restrict Wi-Fi access to known devices, or Internet → Filters → Access Profiles."
            ),
            macFilterStepsUr = listOf(
                "Wi-Fi → Security ya Internet → Filters mein ja kar kisi bhi device ki access block/unblock karein."
            ),
            lanPortStepsEn = listOf(
                "Open Home Network → Network → Network Settings → LAN Settings.",
                "Set LAN1–LAN4 to Power Mode (1 Gbit/s) instead of Green Mode if needed."
            ),
            lanPortStepsUr = listOf(
                "Home Network → Network Settings → LAN Settings mein LAN1–LAN4 ports ON/Power Mode par karein."
            ),
            dhcpStepsEn = listOf(
                "Open Home Network → Network → Network Settings → IPv4 Addresses.",
                "Enable DHCP Server for main router; disable when configured as Mesh Repeater / IP Client."
            ),
            dhcpStepsUr = listOf(
                "Network Settings → IPv4 Addresses mein Main router ke liye DHCP ON aur Mesh Repeater ke liye OFF karein."
            )
        )
    )

    fun generatePassphrase(
        length: Int,
        includeUpper: Boolean,
        includeLower: Boolean,
        includeDigits: Boolean,
        includeSymbols: Boolean
    ): String {
        val upper = "ABCDEFGHJKLMNPQRSTUVWXYZ"
        val lower = "abcdefghijkmnopqrstuvwxyz"
        val digits = "23456789"
        val symbols = "!@#\$%^&*-_+=?"

        val pools = mutableListOf<String>()
        if (includeUpper) pools.add(upper)
        if (includeLower) pools.add(lower)
        if (includeDigits) pools.add(digits)
        if (includeSymbols) pools.add(symbols)
        if (pools.isEmpty()) pools.add(lower + digits)

        val combined = pools.joinToString("")
        val safeLen = length.coerceIn(8, 64)
        val chars = CharArray(safeLen)

        var idx = 0
        for (pool in pools) {
            if (idx < safeLen) {
                chars[idx++] = pool[secureRandom.nextInt(pool.length)]
            }
        }
        while (idx < safeLen) {
            chars[idx++] = combined[secureRandom.nextInt(combined.length)]
        }

        for (i in safeLen - 1 downTo 1) {
            val j = secureRandom.nextInt(i + 1)
            val tmp = chars[i]
            chars[i] = chars[j]
            chars[j] = tmp
        }
        return String(chars)
    }
}
