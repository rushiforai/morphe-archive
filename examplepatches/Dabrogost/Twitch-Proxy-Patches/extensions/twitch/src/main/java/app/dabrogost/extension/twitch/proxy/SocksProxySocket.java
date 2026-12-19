package app.dabrogost.extension.twitch.proxy;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Self-contained SOCKS5 / SOCKS5h (RFC 1928 &amp; RFC 1929) and SOCKS4 / SOCKS4a tunneling socket.
 *
 * <p>Replaces Android's {@code SocksSocketImpl} for the configured proxy so credentials never
 * touch global {@link java.net.Authenticator}, remote DNS ({@code ATYP=0x03} / SOCKS4a) avoids DNS
 * leaks, multi-IP proxy hosts fail over cleanly, and cancellation via {@link #close()} interrupts
 * in-flight connects immediately. Once {@link #connect} finishes, {@link #unwrapConnectedSocket()}
 * returns the real OS {@link Socket} (with its native {@code FileDescriptor}) directly to OkHttp
 * and Android Conscrypt.
 */
final class SocksProxySocket extends Socket {
    private static final int DEFAULT_TIMEOUT_MS = 10_000;

    private static final byte SOCKS5_VERSION = 0x05;
    private static final byte SOCKS5_CMD_CONNECT = 0x01;
    private static final byte SOCKS5_RSV = 0x00;
    private static final byte SOCKS5_ATYP_IPV4 = 0x01;
    private static final byte SOCKS5_ATYP_DOMAIN = 0x03;
    private static final byte SOCKS5_ATYP_IPV6 = 0x04;
    private static final byte SOCKS5_AUTH_NONE = 0x00;
    private static final byte SOCKS5_AUTH_USERPASS = 0x02;
    private static final byte SOCKS5_AUTH_NO_ACCEPTABLE = (byte) 0xFF;
    private static final byte SOCKS5_USERPASS_VERSION = 0x01;
    private static final int SOCKS5_REP_SUCCESS = 0x00;
    private static final int SOCKS5_REP_ADDR_TYPE_NOT_SUPPORTED = 0x08;

    private static final byte SOCKS4_VERSION = 0x04;
    private static final byte SOCKS4_CMD_CONNECT = 0x01;
    private static final int SOCKS4_REP_GRANTED = 0x5A;

    private final ProxyConfig.ParsedProxy config;
    private final Object stateLock = new Object();

    private volatile Socket delegate;
    private volatile boolean closed;
    private int pendingSoTimeout;
    private Boolean pendingTcpNoDelay;
    private Boolean pendingKeepAlive;

    SocksProxySocket(ProxyConfig.ParsedProxy config) {
        super();
        if (config == null || !config.protocol.isSocks()) {
            throw new IllegalArgumentException("Expected a SOCKS proxy configuration");
        }
        this.config = config;
    }

    Socket unwrapConnectedSocket() throws IOException {
        Socket s = delegate;
        if (s == null || closed) {
            throw new SocketException("SOCKS proxy socket is not connected");
        }
        return s;
    }

    @Override
    public void connect(SocketAddress endpoint) throws IOException {
        connect(endpoint, 0);
    }

    @Override
    public void connect(SocketAddress endpoint, int timeout) throws IOException {
        if (!(endpoint instanceof InetSocketAddress)) {
            throw new IllegalArgumentException("Unsupported target address: " + endpoint);
        }
        InetSocketAddress target = (InetSocketAddress) endpoint;
        String targetHost = target.getHostString();
        int targetPort = target.getPort();
        if (targetHost == null || targetHost.isEmpty()) {
            throw new IOException("SOCKS target host is empty");
        }
        if (targetPort < 1 || targetPort > 65535) {
            throw new IOException("SOCKS target port out of range: " + targetPort);
        }

        int effectiveTimeout = timeout > 0 ? timeout : DEFAULT_TIMEOUT_MS;
        InetAddress[] proxyAddrs = resolveProxyAddresses(config.host);

        IOException lastTcpError = null;
        for (int i = 0; i < proxyAddrs.length; i++) {
            InetAddress proxyAddr = proxyAddrs[i];
            if (closed) {
                throw new SocketException("Socket closed");
            }
            try {
                Socket tcp = openAndHandshake(
                        proxyAddr,
                        targetHost,
                        targetPort,
                        effectiveTimeout,
                        false
                );
                synchronized (stateLock) {
                    if (closed) {
                        closeQuietly(tcp);
                        throw new SocketException("Socket closed");
                    }
                    this.delegate = tcp;
                }
                return;
            } catch (SocksAddressTypeFallbackSignal fallback) {
                // Only reached for socks5:// when a legacy proxy explicitly rejects ATYP=0x03 (0x08).
                try {
                    Socket tcp = openAndHandshake(
                            proxyAddr,
                            targetHost,
                            targetPort,
                            effectiveTimeout,
                            true
                    );
                    synchronized (stateLock) {
                        if (closed) {
                            closeQuietly(tcp);
                            throw new SocketException("Socket closed");
                        }
                        this.delegate = tcp;
                    }
                    return;
                } catch (SocksAddressTypeFallbackSignal impossible) {
                    throw new IOException("SOCKS5 proxy rejected both domain and IP address types");
                } catch (TcpConnectFailureException tcpFail) {
                    lastTcpError = tcpFail.cause;
                    if (closed) {
                        throw new SocketException("Socket closed");
                    }
                }
            } catch (TcpConnectFailureException tcpFail) {
                lastTcpError = tcpFail.cause;
                if (closed) {
                    throw new SocketException("Socket closed");
                }
            }
        }

        if (lastTcpError != null) {
            throw lastTcpError;
        }
        throw new IOException("Failed to connect to SOCKS proxy " + config.host + ":" + config.port);
    }

    private Socket openAndHandshake(
            InetAddress proxyAddr,
            String targetHost,
            int targetPort,
            int timeoutMs,
            boolean forceLocalDnsForSocks5
    ) throws IOException, SocksAddressTypeFallbackSignal, TcpConnectFailureException {
        Socket tcp = new Socket();
        int savedSoTimeout;
        synchronized (stateLock) {
            if (closed) {
                closeQuietly(tcp);
                throw new SocketException("Socket closed");
            }
            this.delegate = tcp;
            savedSoTimeout = this.pendingSoTimeout;
            if (pendingTcpNoDelay != null) {
                tcp.setTcpNoDelay(pendingTcpNoDelay);
            }
            if (pendingKeepAlive != null) {
                tcp.setKeepAlive(pendingKeepAlive);
            }
        }

        boolean succeeded = false;
        try {
            try {
                tcp.connect(new InetSocketAddress(proxyAddr, config.port), timeoutMs);
            } catch (IOException e) {
                throw new TcpConnectFailureException(e);
            }

            tcp.setSoTimeout(timeoutMs);
            if (config.protocol.isSocks5()) {
                performSocks5Handshake(tcp, targetHost, targetPort, forceLocalDnsForSocks5);
            } else {
                performSocks4Handshake(tcp, targetHost, targetPort);
            }

            tcp.setSoTimeout(savedSoTimeout);
            succeeded = true;
            return tcp;
        } finally {
            if (!succeeded) {
                closeQuietly(tcp);
                synchronized (stateLock) {
                    if (this.delegate == tcp) {
                        this.delegate = null;
                    }
                }
            }
        }
    }

    private void performSocks5Handshake(
            Socket tcp,
            String targetHost,
            int targetPort,
            boolean forceLocalDns
    ) throws IOException, SocksAddressTypeFallbackSignal {
        InputStream in = tcp.getInputStream();
        OutputStream out = tcp.getOutputStream();

        boolean hasCreds = (config.username != null && !config.username.isEmpty())
                || (config.password != null && !config.password.isEmpty());

        // 1. Greeting: offer NO AUTH (0x00), plus USERNAME/PASSWORD (0x02) when credentials are set.
        if (hasCreds) {
            out.write(new byte[]{SOCKS5_VERSION, 0x02, SOCKS5_AUTH_NONE, SOCKS5_AUTH_USERPASS});
        } else {
            out.write(new byte[]{SOCKS5_VERSION, 0x01, SOCKS5_AUTH_NONE});
        }
        out.flush();

        byte[] methodReply = new byte[2];
        readFully(in, methodReply, 0, 2);
        if (methodReply[0] != SOCKS5_VERSION) {
            throw new IOException(
                    "Invalid SOCKS5 server version: 0x" + toHex(methodReply[0]));
        }

        byte chosenMethod = methodReply[1];
        if (chosenMethod == SOCKS5_AUTH_NO_ACCEPTABLE) {
            throw new IOException(hasCreds
                    ? "SOCKS5 proxy rejected authentication methods"
                    : "SOCKS5 proxy requires authentication (no credentials configured)");
        } else if (chosenMethod == SOCKS5_AUTH_USERPASS) {
            if (!hasCreds) {
                throw new IOException("SOCKS5 proxy requested username/password authentication");
            }
            byte[] userBytes = (config.username == null ? "" : config.username)
                    .getBytes(StandardCharsets.UTF_8);
            byte[] passBytes = (config.password == null ? "" : config.password)
                    .getBytes(StandardCharsets.UTF_8);
            if (userBytes.length > 255 || passBytes.length > 255) {
                throw new IOException("SOCKS5 credentials exceed 255-byte RFC 1929 limit");
            }
            byte[] authReq = new byte[3 + userBytes.length + passBytes.length];
            authReq[0] = SOCKS5_USERPASS_VERSION;
            authReq[1] = (byte) userBytes.length;
            System.arraycopy(userBytes, 0, authReq, 2, userBytes.length);
            authReq[2 + userBytes.length] = (byte) passBytes.length;
            System.arraycopy(passBytes, 0, authReq, 3 + userBytes.length, passBytes.length);
            out.write(authReq);
            out.flush();

            byte[] authReply = new byte[2];
            readFully(in, authReply, 0, 2);
            if (authReply[0] != SOCKS5_USERPASS_VERSION) {
                throw new IOException(
                        "Invalid SOCKS5 auth subnegotiation version: 0x" + toHex(authReply[0]));
            }
            if (authReply[1] != 0x00) {
                throw new IOException(
                        "SOCKS5 authentication failed (wrong username or password, status=0x"
                                + toHex(authReply[1]) + ")");
            }
        } else if (chosenMethod != SOCKS5_AUTH_NONE) {
            throw new IOException(
                    "Unsupported SOCKS5 authentication method selected: 0x" + toHex(chosenMethod));
        }

        // 2. CONNECT request
        ByteArrayOutputStream req = new ByteArrayOutputStream(32);
        req.write(SOCKS5_VERSION);
        req.write(SOCKS5_CMD_CONNECT);
        req.write(SOCKS5_RSV);

        boolean sentDomain = false;
        byte[] ipv4Literal = parseIpv4Literal(targetHost);
        byte[] ipv6Literal = ipv4Literal == null ? parseIpv6Literal(targetHost) : null;
        if (ipv4Literal != null) {
            req.write(SOCKS5_ATYP_IPV4);
            req.write(ipv4Literal, 0, 4);
        } else if (ipv6Literal != null) {
            req.write(SOCKS5_ATYP_IPV6);
            req.write(ipv6Literal, 0, 16);
        } else if (!forceLocalDns) {
            byte[] hostBytes = targetHost.getBytes(StandardCharsets.UTF_8);
            if (hostBytes.length == 0 || hostBytes.length > 255) {
                throw new IOException("SOCKS5 target hostname invalid length: " + hostBytes.length);
            }
            req.write(SOCKS5_ATYP_DOMAIN);
            req.write(hostBytes.length);
            req.write(hostBytes, 0, hostBytes.length);
            sentDomain = true;
        } else {
            InetAddress resolved = InetAddress.getByName(targetHost);
            byte[] addrBytes = resolved.getAddress();
            if (addrBytes.length == 4) {
                req.write(SOCKS5_ATYP_IPV4);
                req.write(addrBytes, 0, 4);
            } else if (addrBytes.length == 16) {
                req.write(SOCKS5_ATYP_IPV6);
                req.write(addrBytes, 0, 16);
            } else {
                throw new IOException("Unsupported resolved IP length: " + addrBytes.length);
            }
        }
        req.write((targetPort >> 8) & 0xFF);
        req.write(targetPort & 0xFF);

        out.write(req.toByteArray());
        out.flush();

        // 3. CONNECT reply: [VER, REP, RSV, ATYP, BND.ADDR, BND.PORT]
        byte[] header = new byte[4];
        readFully(in, header, 0, 4);
        if (header[0] != SOCKS5_VERSION) {
            throw new IOException("Invalid SOCKS5 reply version: 0x" + toHex(header[0]));
        }
        int rep = header[1] & 0xFF;
        if (rep != SOCKS5_REP_SUCCESS) {
            if (rep == SOCKS5_REP_ADDR_TYPE_NOT_SUPPORTED
                    && sentDomain
                    && !forceLocalDns
                    && config.protocol == ProxyConfig.ProxyProtocol.SOCKS5) {
                throw new SocksAddressTypeFallbackSignal();
            }
            throw new IOException("SOCKS5 CONNECT failed: " + describeSocks5Reply(rep));
        }

        // Drain BND.ADDR + BND.PORT completely with zero read-ahead.
        byte atyp = header[3];
        if (atyp == SOCKS5_ATYP_IPV4) {
            skipFully(in, 4 + 2);
        } else if (atyp == SOCKS5_ATYP_IPV6) {
            skipFully(in, 16 + 2);
        } else if (atyp == SOCKS5_ATYP_DOMAIN) {
            int domainLen = in.read();
            if (domainLen < 0) {
                throw new EOFException("Unexpected EOF reading SOCKS5 reply domain length");
            }
            skipFully(in, domainLen + 2);
        } else {
            throw new IOException("Invalid SOCKS5 reply address type: 0x" + toHex(atyp));
        }
    }

    private void performSocks4Handshake(Socket tcp, String targetHost, int targetPort)
            throws IOException {
        InputStream in = tcp.getInputStream();
        OutputStream out = tcp.getOutputStream();

        byte[] userBytes = config.username == null
                ? new byte[0]
                : config.username.getBytes(StandardCharsets.UTF_8);

        byte[] ipv4 = parseIpv4Literal(targetHost);
        boolean sendSocks4aDomain = false;
        if (ipv4 == null) {
            if (config.protocol == ProxyConfig.ProxyProtocol.SOCKS4A) {
                if (parseIpv6Literal(targetHost) != null) {
                    throw new IOException("SOCKS4a does not support IPv6 targets");
                }
                ipv4 = new byte[]{0x00, 0x00, 0x00, 0x01};
                sendSocks4aDomain = true;
            } else {
                InetAddress[] resolved = InetAddress.getAllByName(targetHost);
                for (InetAddress addr : resolved) {
                    if (addr instanceof Inet4Address) {
                        ipv4 = addr.getAddress();
                        break;
                    }
                }
                if (ipv4 == null) {
                    throw new IOException(
                            "SOCKS4 requires an IPv4 address for " + targetHost);
                }
            }
        }

        ByteArrayOutputStream req = new ByteArrayOutputStream(32);
        req.write(SOCKS4_VERSION);
        req.write(SOCKS4_CMD_CONNECT);
        req.write((targetPort >> 8) & 0xFF);
        req.write(targetPort & 0xFF);
        req.write(ipv4, 0, 4);
        req.write(userBytes, 0, userBytes.length);
        req.write(0x00);
        if (sendSocks4aDomain) {
            byte[] hostBytes = targetHost.getBytes(StandardCharsets.UTF_8);
            req.write(hostBytes, 0, hostBytes.length);
            req.write(0x00);
        }

        out.write(req.toByteArray());
        out.flush();

        byte[] reply = new byte[8];
        readFully(in, reply, 0, 8);
        if (reply[0] != 0x00) {
            throw new IOException("Invalid SOCKS4 reply version byte: 0x" + toHex(reply[0]));
        }
        int status = reply[1] & 0xFF;
        if (status != SOCKS4_REP_GRANTED) {
            throw new IOException("SOCKS4 CONNECT failed: " + describeSocks4Reply(status));
        }
    }

    private static InetAddress[] resolveProxyAddresses(String host) throws UnknownHostException {
        byte[] ipv4 = parseIpv4Literal(host);
        if (ipv4 != null) {
            return new InetAddress[]{InetAddress.getByAddress(host, ipv4)};
        }
        byte[] ipv6 = parseIpv6Literal(host);
        if (ipv6 != null) {
            return new InetAddress[]{InetAddress.getByAddress(host, ipv6)};
        }
        InetAddress[] all = InetAddress.getAllByName(host);
        if (all == null || all.length == 0) {
            throw new UnknownHostException("No addresses returned for proxy host: " + host);
        }
        return all;
    }

    private static void readFully(InputStream in, byte[] buf, int off, int len) throws IOException {
        int total = 0;
        while (total < len) {
            int n = in.read(buf, off + total, len - total);
            if (n < 0) {
                throw new EOFException("SOCKS proxy closed connection during handshake");
            }
            total += n;
        }
    }

    private static void skipFully(InputStream in, int len) throws IOException {
        if (len <= 0) {
            return;
        }
        byte[] sink = new byte[Math.min(len, 256)];
        int remaining = len;
        while (remaining > 0) {
            int chunk = Math.min(remaining, sink.length);
            readFully(in, sink, 0, chunk);
            remaining -= chunk;
        }
    }

    /**
     * Pure numeric IPv4 literal parser (never performs DNS lookups).
     */
    static byte[] parseIpv4Literal(String host) {
        if (host == null || host.isEmpty()) {
            return null;
        }
        int len = host.length();
        int octet = 0;
        int octetDigits = 0;
        int part = 0;
        byte[] out = new byte[4];
        for (int i = 0; i < len; i++) {
            char c = host.charAt(i);
            if (c >= '0' && c <= '9') {
                if (octetDigits > 0 && octet == 0) {
                    return null; // disallow leading zeros
                }
                octet = octet * 10 + (c - '0');
                octetDigits++;
                if (octet > 255) {
                    return null;
                }
            } else if (c == '.') {
                if (octetDigits == 0 || part >= 3) {
                    return null;
                }
                out[part++] = (byte) octet;
                octet = 0;
                octetDigits = 0;
            } else {
                return null;
            }
        }
        if (part != 3 || octetDigits == 0) {
            return null;
        }
        out[3] = (byte) octet;
        return out;
    }

    /**
     * Pure numeric IPv6 literal parser (never performs DNS lookups).
     */
    static byte[] parseIpv6Literal(String host) {
        if (host == null || host.indexOf(':') < 0) {
            return null;
        }
        String s = host;
        if (s.startsWith("[") && s.endsWith("]") && s.length() > 2) {
            s = s.substring(1, s.length() - 1);
        }
        int len = s.length();
        if (len < 2) {
            return null;
        }
        byte[] addr = new byte[16];
        int b = 0;
        int compress = -1;
        int i = 0;
        if (s.charAt(0) == ':') {
            if (s.charAt(1) != ':') {
                return null;
            }
            i = 2;
            compress = 0;
        }
        while (i < len) {
            if (b == 16) {
                return null;
            }
            if (s.charAt(i) == ':') {
                if (compress != -1) {
                    return null;
                }
                i++;
                compress = b;
                if (i == len) {
                    break;
                }
                continue;
            }
            int groupStart = i;
            int value = 0;
            int digits = 0;
            while (i < len) {
                char c = s.charAt(i);
                int d = Character.digit(c, 16);
                if (d < 0) {
                    break;
                }
                value = (value << 4) | d;
                digits++;
                if (digits > 4) {
                    return null;
                }
                i++;
            }
            if (i < len && s.charAt(i) == '.') {
                // Embedded IPv4 suffix (e.g., ::ffff:192.0.2.1)
                if (b > 12) {
                    return null;
                }
                byte[] ipv4 = parseIpv4Literal(s.substring(groupStart));
                if (ipv4 == null) {
                    return null;
                }
                System.arraycopy(ipv4, 0, addr, b, 4);
                b += 4;
                i = len;
                break;
            }
            if (digits == 0) {
                return null;
            }
            addr[b++] = (byte) ((value >> 8) & 0xFF);
            addr[b++] = (byte) (value & 0xFF);
            if (i < len) {
                if (s.charAt(i) != ':') {
                    return null;
                }
                i++;
                if (i == len) {
                    return null; // trailing single ':'
                }
            }
        }
        if (b == 16) {
            return compress == -1 ? addr : null;
        }
        if (compress == -1) {
            return null;
        }
        int tailLen = b - compress;
        int shift = 16 - b;
        System.arraycopy(addr, compress, addr, compress + shift, tailLen);
        for (int k = compress; k < compress + shift; k++) {
            addr[k] = 0;
        }
        return addr;
    }

    private static String describeSocks5Reply(int code) {
        switch (code) {
            case 0x01: return "General SOCKS server failure (0x01)";
            case 0x02: return "Connection not allowed by ruleset (0x02)";
            case 0x03: return "Network unreachable (0x03)";
            case 0x04: return "Host unreachable (0x04)";
            case 0x05: return "Connection refused (0x05)";
            case 0x06: return "TTL expired (0x06)";
            case 0x07: return "Command not supported (0x07)";
            case 0x08: return "Address type not supported (0x08)";
            default: return "Error code 0x" + toHex((byte) code);
        }
    }

    private static String describeSocks4Reply(int code) {
        switch (code) {
            case 0x5B: return "Request rejected or failed (0x5B)";
            case 0x5C: return "Cannot connect to identd (0x5C)";
            case 0x5D: return "User ID mismatch (0x5D)";
            default: return "Error code 0x" + toHex((byte) code);
        }
    }

    private static String toHex(byte b) {
        return String.format(Locale.ROOT, "%02X", b & 0xFF);
    }

    private static void closeQuietly(Socket socket) {
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }

    private static final class SocksAddressTypeFallbackSignal extends Exception {
        SocksAddressTypeFallbackSignal() {
            super(null, null, false, false);
        }
    }

    private static final class TcpConnectFailureException extends Exception {
        final IOException cause;

        TcpConnectFailureException(IOException cause) {
            super(cause);
            this.cause = cause;
        }
    }

    // -------------------------------------------------------------------------
    // Socket delegation (used during pre-connect setup, cancellation, and tests)
    // -------------------------------------------------------------------------

    private Socket requireDelegate() throws SocketException {
        Socket s = delegate;
        if (s == null) {
            throw new SocketException("Socket is not connected");
        }
        return s;
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return requireDelegate().getInputStream();
    }

    @Override
    public OutputStream getOutputStream() throws IOException {
        return requireDelegate().getOutputStream();
    }

    @Override
    public void close() throws IOException {
        Socket toClose;
        synchronized (stateLock) {
            closed = true;
            toClose = delegate;
        }
        if (toClose != null) {
            toClose.close();
        }
    }

    @Override
    public boolean isClosed() {
        Socket s = delegate;
        return closed || (s != null && s.isClosed());
    }

    @Override
    public boolean isConnected() {
        Socket s = delegate;
        return s != null && s.isConnected();
    }

    @Override
    public boolean isBound() {
        Socket s = delegate;
        return s != null && s.isBound();
    }

    @Override
    public boolean isInputShutdown() {
        Socket s = delegate;
        return s != null && s.isInputShutdown();
    }

    @Override
    public boolean isOutputShutdown() {
        Socket s = delegate;
        return s != null && s.isOutputShutdown();
    }

    @Override
    public void shutdownInput() throws IOException {
        requireDelegate().shutdownInput();
    }

    @Override
    public void shutdownOutput() throws IOException {
        requireDelegate().shutdownOutput();
    }

    @Override
    public void setSoTimeout(int timeout) throws SocketException {
        Socket s;
        synchronized (stateLock) {
            this.pendingSoTimeout = timeout;
            s = this.delegate;
        }
        if (s != null) {
            s.setSoTimeout(timeout);
        }
    }

    @Override
    public int getSoTimeout() throws SocketException {
        Socket s = delegate;
        return s != null ? s.getSoTimeout() : pendingSoTimeout;
    }

    @Override
    public void setTcpNoDelay(boolean on) throws SocketException {
        Socket s;
        synchronized (stateLock) {
            this.pendingTcpNoDelay = on;
            s = this.delegate;
        }
        if (s != null) {
            s.setTcpNoDelay(on);
        }
    }

    @Override
    public boolean getTcpNoDelay() throws SocketException {
        Socket s = delegate;
        return s != null ? s.getTcpNoDelay() : Boolean.TRUE.equals(pendingTcpNoDelay);
    }

    @Override
    public void setKeepAlive(boolean on) throws SocketException {
        Socket s;
        synchronized (stateLock) {
            this.pendingKeepAlive = on;
            s = this.delegate;
        }
        if (s != null) {
            s.setKeepAlive(on);
        }
    }

    @Override
    public boolean getKeepAlive() throws SocketException {
        Socket s = delegate;
        return s != null ? s.getKeepAlive() : Boolean.TRUE.equals(pendingKeepAlive);
    }

    @Override
    public InetAddress getInetAddress() {
        Socket s = delegate;
        return s != null ? s.getInetAddress() : null;
    }

    @Override
    public InetAddress getLocalAddress() {
        Socket s = delegate;
        return s != null ? s.getLocalAddress() : super.getLocalAddress();
    }

    @Override
    public int getPort() {
        Socket s = delegate;
        return s != null ? s.getPort() : 0;
    }

    @Override
    public int getLocalPort() {
        Socket s = delegate;
        return s != null ? s.getLocalPort() : -1;
    }

    @Override
    public SocketAddress getRemoteSocketAddress() {
        Socket s = delegate;
        return s != null ? s.getRemoteSocketAddress() : null;
    }

    @Override
    public SocketAddress getLocalSocketAddress() {
        Socket s = delegate;
        return s != null ? s.getLocalSocketAddress() : null;
    }

    @Override
    public SocketChannel getChannel() {
        return null;
    }

    @Override
    public String toString() {
        return "SocksProxySocket[" + config.maskedDescription() + "]";
    }
}
