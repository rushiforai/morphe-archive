"""Relays the phone app's connection to the watch emulator, and adds button presses to it.

The emulator's keyboard turns every hold into a short press, and `pebble emu-button` needs the connection that
the phone app is using.

Usage: relay.py <listen port> <emulator port> <button port>
Button port input: one "<buttons> <milliseconds>" line per press, where buttons is a bit mask.
"""
import socket
import socketserver
import struct
import sys
import threading
import time

listen_port, emulator_port, button_port = map(int, sys.argv[1:])
HEADER = struct.Struct(">HHH")
FOOTER_SIZE = 2
PROTOCOL_BUTTON = 8
lock = threading.Lock()
emulator = None


def read_exactly(source, size):
    data = b""
    while len(data) < size:
        chunk = source.recv(size - len(data))
        if not chunk:
            raise ConnectionError
        data += chunk
    return data


def send_buttons(state):
    with lock:
        emulator.sendall(HEADER.pack(0xFEED, PROTOCOL_BUTTON, 1) + bytes([state]) + b"\xbe\xef")


def copy_from_emulator(source, target):
    try:
        while data := source.recv(4096):
            target.sendall(data)
    except OSError:
        pass
    target.close()


class Phone(socketserver.BaseRequestHandler):
    def handle(self):
        global emulator
        emulator = socket.create_connection(("127.0.0.1", emulator_port))
        threading.Thread(target=copy_from_emulator, args=(emulator, self.request), daemon=True).start()
        try:
            while True:
                # Whole packets only, so that a button press never lands inside one.
                header = read_exactly(self.request, HEADER.size)
                rest = read_exactly(self.request, HEADER.unpack(header)[2] + FOOTER_SIZE)
                with lock:
                    emulator.sendall(header + rest)
        except OSError:
            emulator.close()


class Buttons(socketserver.StreamRequestHandler):
    def handle(self):
        for line in self.rfile:
            state, milliseconds = map(int, line.split())
            send_buttons(state)
            time.sleep(milliseconds / 1000)
            send_buttons(0)
            self.wfile.write(b"ok\n")


class Server(socketserver.ThreadingTCPServer):
    allow_reuse_address = True
    daemon_threads = True


threading.Thread(target=Server(("127.0.0.1", button_port), Buttons).serve_forever, daemon=True).start()
Server(("127.0.0.1", listen_port), Phone).serve_forever()
