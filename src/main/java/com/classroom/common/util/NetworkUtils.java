package com.classroom.common.util;

import java.net.*;
import java.util.Enumeration;
import java.util.logging.Logger;

/**
 * Utility class for common network operations used by both server and client.
 */
public final class NetworkUtils {

    private static final Logger LOGGER = Logger.getLogger(NetworkUtils.class.getName());

    private NetworkUtils() {
        // Utility class — do not instantiate
    }

    /**
     * Attempts to find the machine's primary LAN IPv4 address.
     * Prefers non-loopback, non-link-local addresses on active interfaces.
     *
     * @return the LAN IP address string, or {@code "127.0.0.1"} if not found
     */
    public static String getLocalIpAddress() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (SocketException e) {
            LOGGER.warning("Failed to determine local IP: " + e.getMessage());
        }
        return "127.0.0.1";
    }

    /**
     * Validates that a port number is in the acceptable range (1024–65535).
     *
     * @param port the port number to validate
     * @return {@code true} if valid
     */
    public static boolean isValidPort(int port) {
        return port >= 1024 && port <= 65535;
    }

    /**
     * Validates that a string represents a valid IPv4 address.
     *
     * @param ip the string to validate
     * @return {@code true} if the string is a valid IPv4 address
     */
    public static boolean isValidIpAddress(String ip) {
        if (ip == null || ip.isBlank()) return false;
        String[] parts = ip.split("\\.");
        if (parts.length != 4) return false;
        try {
            for (String part : parts) {
                int val = Integer.parseInt(part);
                if (val < 0 || val > 255) return false;
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
