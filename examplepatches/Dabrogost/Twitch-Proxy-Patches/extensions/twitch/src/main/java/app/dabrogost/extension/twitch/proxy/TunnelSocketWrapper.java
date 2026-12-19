package app.dabrogost.extension.twitch.proxy;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketException;
import java.nio.channels.SocketChannel;
import javax.net.ssl.SSLSocket;

/**
 * Wraps an already-handshaked outer {@link SSLSocket} without exposing a native
 * {@link java.io.FileDescriptor}.
 *
 * <p>On Android Conscrypt, passing an {@link SSLSocket} directly into
 * {@link javax.net.ssl.SSLSocketFactory#createSocket(Socket, String, int, boolean)} can cause
 * Conscrypt to unwrap the raw TCP descriptor and bypass the outer TLS layer. Returning a fresh
 * {@link Socket} wrapper whose {@code impl} has no FD forces Conscrypt to use its stream-backed
 * {@code ConscryptEngineSocket} cleanly layered inside the HTTPS proxy tunnel.
 */
final class TunnelSocketWrapper extends Socket {
    private final SSLSocket outer;

    TunnelSocketWrapper(SSLSocket outer) {
        super();
        if (outer == null) {
            throw new IllegalArgumentException("outer SSLSocket must not be null");
        }
        this.outer = outer;
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return outer.getInputStream();
    }

    @Override
    public OutputStream getOutputStream() throws IOException {
        return outer.getOutputStream();
    }

    @Override
    public synchronized void close() throws IOException {
        outer.close();
    }

    @Override
    public boolean isClosed() {
        return outer.isClosed();
    }

    @Override
    public boolean isConnected() {
        return outer.isConnected();
    }

    @Override
    public boolean isBound() {
        return outer.isBound();
    }

    @Override
    public boolean isInputShutdown() {
        return outer.isInputShutdown();
    }

    @Override
    public boolean isOutputShutdown() {
        return outer.isOutputShutdown();
    }

    @Override
    public void shutdownInput() throws IOException {
        outer.shutdownInput();
    }

    @Override
    public void shutdownOutput() throws IOException {
        outer.shutdownOutput();
    }

    @Override
    public synchronized void setSoTimeout(int timeout) throws SocketException {
        outer.setSoTimeout(timeout);
    }

    @Override
    public synchronized int getSoTimeout() throws SocketException {
        return outer.getSoTimeout();
    }

    @Override
    public void setTcpNoDelay(boolean on) throws SocketException {
        outer.setTcpNoDelay(on);
    }

    @Override
    public boolean getTcpNoDelay() throws SocketException {
        return outer.getTcpNoDelay();
    }

    @Override
    public void setKeepAlive(boolean on) throws SocketException {
        outer.setKeepAlive(on);
    }

    @Override
    public boolean getKeepAlive() throws SocketException {
        return outer.getKeepAlive();
    }

    @Override
    public synchronized void setSendBufferSize(int size) throws SocketException {
        outer.setSendBufferSize(size);
    }

    @Override
    public synchronized int getSendBufferSize() throws SocketException {
        return outer.getSendBufferSize();
    }

    @Override
    public synchronized void setReceiveBufferSize(int size) throws SocketException {
        outer.setReceiveBufferSize(size);
    }

    @Override
    public synchronized int getReceiveBufferSize() throws SocketException {
        return outer.getReceiveBufferSize();
    }

    @Override
    public void setOOBInline(boolean on) throws SocketException {
        outer.setOOBInline(on);
    }

    @Override
    public boolean getOOBInline() throws SocketException {
        return outer.getOOBInline();
    }

    @Override
    public void setSoLinger(boolean on, int linger) throws SocketException {
        outer.setSoLinger(on, linger);
    }

    @Override
    public int getSoLinger() throws SocketException {
        return outer.getSoLinger();
    }

    @Override
    public void setTrafficClass(int tc) throws SocketException {
        outer.setTrafficClass(tc);
    }

    @Override
    public int getTrafficClass() throws SocketException {
        return outer.getTrafficClass();
    }

    @Override
    public InetAddress getInetAddress() {
        return outer.getInetAddress();
    }

    @Override
    public InetAddress getLocalAddress() {
        return outer.getLocalAddress();
    }

    @Override
    public int getPort() {
        return outer.getPort();
    }

    @Override
    public int getLocalPort() {
        return outer.getLocalPort();
    }

    @Override
    public SocketAddress getRemoteSocketAddress() {
        return outer.getRemoteSocketAddress();
    }

    @Override
    public SocketAddress getLocalSocketAddress() {
        return outer.getLocalSocketAddress();
    }

    @Override
    public SocketChannel getChannel() {
        return null;
    }

    @Override
    public String toString() {
        return "TunnelSocketWrapper[" + outer + "]";
    }
}
