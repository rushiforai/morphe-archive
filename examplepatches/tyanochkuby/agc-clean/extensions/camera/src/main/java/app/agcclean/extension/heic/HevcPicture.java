package app.agcclean.extension.heic;

/** A compressed photo with start codes. A decoder needs the parameters first. */
final class HevcPicture {
    final byte[] parameters, data;
    HevcPicture(byte[] parameters, byte[] data) { this.parameters = parameters; this.data = data; }
}
