#!/usr/bin/env python3
"""Small HTTP and SOCKS5 proxies on 127.0.0.1, for bin/test-proxy and for trying an app behind a proxy.

Prints one "name port" line for each proxy, then "ready", then a line for every connection a proxy is asked for.
Names ending in .invalid don't exist, so the proxy answers those itself; every other host is connected to for real.
The other proxies fail in one way each: refuse says no, hang never answers, drop closes the connection.
"""
import select
import socket
import socketserver
import sys
import threading


def read_exactly(connection, count):
    data = b''
    while len(data) < count:
        more = connection.recv(count - len(data))
        if not more:
            raise ConnectionError('closed early')
        data += more
    return data


def read_head(connection):
    head = b''
    while not head.endswith(b'\r\n\r\n'):
        head += read_exactly(connection, 1)
    return head.decode('latin-1')


def relay(one, other):
    while True:
        for source in select.select([one, other], [], [])[0]:
            data = source.recv(65536)
            if not data:
                return
            (other if source is one else one).sendall(data)


class Handler(socketserver.BaseRequestHandler):
    def handle(self):
        kind, _, trouble = self.server.name.partition('-')
        try:
            host, port = self.http(trouble) if kind == 'http' else self.socks(trouble)
            if host is None:
                return
            print(f'{self.server.name}: {host}:{port}', flush=True)
            self.serve(host, port)
        except OSError as error:
            print(f'{self.server.name}: ended, {error}', flush=True)

    def hang(self):
        # Until the client gives up.
        while self.request.recv(4096):
            pass
        return None, None

    def http(self, trouble):
        if trouble == 'hang':
            return self.hang()
        method, target, *_ = read_head(self.request).split(' ')
        if trouble == 'drop':
            return None, None
        if trouble == 'refuse' or method != 'CONNECT':
            self.request.sendall(b'HTTP/1.1 407 Proxy Authentication Required\r\nContent-Length: 0\r\n\r\n')
            return None, None
        host, _, port = target.rpartition(':')
        self.request.sendall(b'HTTP/1.1 200 Connection established\r\n\r\n')
        return host.strip('[]'), int(port)

    def socks(self, trouble):
        if trouble == 'hang':
            return self.hang()
        _, count = read_exactly(self.request, 2)
        read_exactly(self.request, count)
        if trouble == 'drop':
            return None, None
        self.request.sendall(b'\x05\x00')
        _, _, _, address = read_exactly(self.request, 4)
        if address == 3:
            host = read_exactly(self.request, read_exactly(self.request, 1)[0]).decode()
        else:
            family, size = (socket.AF_INET, 4) if address == 1 else (socket.AF_INET6, 16)
            host = socket.inet_ntop(family, read_exactly(self.request, size))
        port = int.from_bytes(read_exactly(self.request, 2), 'big')
        reply = 2 if trouble == 'refuse' else 0
        self.request.sendall(bytes([5, reply, 0, 1, 0, 0, 0, 0, 0, 0]))
        return (None, None) if reply else (host, port)

    def serve(self, host, port):
        if host.endswith('.invalid'):
            read_head(self.request)
            body = ('through ' + self.server.name).encode()
            self.request.sendall(b'HTTP/1.1 200 OK\r\nContent-Length: %d\r\n\r\n' % len(body) + body)
            return
        with socket.create_connection((host, port), timeout=15) as upstream:
            upstream.settimeout(None)
            relay(self.request, upstream)


class Server(socketserver.ThreadingTCPServer):
    daemon_threads = True
    allow_reuse_address = True


if __name__ == '__main__':
    for name in ('http', 'http-refuse', 'http-hang', 'http-drop', 'socks', 'socks-refuse', 'socks-hang', 'socks-drop'):
        server = Server(('127.0.0.1', 0), Handler)
        server.name = name
        threading.Thread(target=server.serve_forever, daemon=True).start()
        print(name, server.server_address[1], flush=True)
    print('ready', flush=True)
    try:
        threading.Event().wait()
    except KeyboardInterrupt:
        sys.exit(0)
