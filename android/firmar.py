#!/usr/bin/env python3
"""Firma un APK (esquemas v1 y v2) con la clave de LinkCraft.
Uso: firmar.py entrada.apk salida.apk clave.p12 contraseña
Necesita el JDK (jarsigner) y el paquete de Python «cryptography». La clave NO va en el repositorio."""
import sys, struct, hashlib, subprocess, zipfile, tempfile, os, shutil
from cryptography.hazmat.primitives.serialization import pkcs12, Encoding, PublicFormat
from cryptography.hazmat.primitives import hashes
from cryptography.hazmat.primitives.asymmetric import padding

src, out, ks, pw = sys.argv[1:5]
tmp = tempfile.mktemp('.apk'); shutil.copy(src, tmp)
subprocess.run(['jarsigner', '-storetype', 'PKCS12', '-keystore', ks, '-storepass:env', 'KSP', '-sigalg', 'SHA256withRSA', '-digestalg', 'SHA-256', '-sigfile', 'LINKCRAF', tmp, 'linkcraft'],
               check=True, stdout=subprocess.DEVNULL, env={**os.environ, 'KSP': pw})

# --- alineación a 4 bytes de lo que va sin comprimir (jarsigner la pierde) ---
raw = open(tmp, 'rb').read(); body = bytearray(); cd = bytearray(); n = 0
for i in zipfile.ZipFile(tmp).infolist():
    nl, el = struct.unpack('<HH', raw[i.header_offset + 26:i.header_offset + 30])
    data = raw[i.header_offset + 30 + nl + el:][:i.compress_size]; name = i.filename.encode(); off = len(body)
    pad = (-(off + 30 + len(name))) % 4 if i.compress_type == 0 else 0
    d = (((i.date_time[0] - 1980) << 9 | i.date_time[1] << 5 | i.date_time[2]) & 0xffff); t = i.date_time[3] << 11 | i.date_time[4] << 5 | i.date_time[5] // 2
    core = struct.pack('<HHHHIII', i.flag_bits & 0x800, i.compress_type, t, d, i.CRC, i.compress_size, i.file_size)
    body += b'PK\3\4' + struct.pack('<H', 20) + core + struct.pack('<HH', len(name), pad) + name + b'\0' * pad + data
    cd += b'PK\1\2' + struct.pack('<HH', 20, 20) + core + struct.pack('<HHHHHII', len(name), 0, 0, 0, 0, 0, off) + name; n += 1
eocd = lambda at: b'PK\5\6' + struct.pack('<HHHHIIH', 0, 0, n, n, len(cd), at, 0)

# --- firma v2: bloque entre el contenido y el directorio central ---
key, cert, _ = pkcs12.load_key_and_certificates(open(ks, 'rb').read(), pw.encode())
lp = lambda b: struct.pack('<I', len(b)) + b
chunks = [bytes(p[k:k + (1 << 20)]) for p in (body, cd, eocd(len(body))) for k in range(0, len(p), 1 << 20)]
top = hashlib.sha256(b'\x5a' + struct.pack('<I', len(chunks)) + b''.join(hashlib.sha256(b'\xa5' + struct.pack('<I', len(c)) + c).digest() for c in chunks)).digest()
ALG = 0x0103                                            # RSASSA-PKCS1-v1_5 con SHA2-256
signed = lp(lp(struct.pack('<I', ALG) + lp(top))) + lp(lp(cert.public_bytes(Encoding.DER))) + lp(b'')
sig = key.sign(signed, padding.PKCS1v15(), hashes.SHA256())
signer = lp(signed) + lp(lp(struct.pack('<I', ALG) + lp(sig))) + lp(key.public_key().public_bytes(Encoding.DER, PublicFormat.SubjectPublicKeyInfo))
v2 = lp(lp(signer)); pair = struct.pack('<QI', len(v2) + 4, 0x7109871a) + v2
size = len(pair) + 24
block = struct.pack('<Q', size) + pair + struct.pack('<Q', size) + b'APK Sig Block 42'
open(out, 'wb').write(bytes(body) + block + bytes(cd) + eocd(len(body) + len(block)))
os.remove(tmp); print(out, os.path.getsize(out), 'bytes · SHA-256 del certificado:', cert.fingerprint(hashes.SHA256()).hex())
