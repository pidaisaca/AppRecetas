import 'dart:convert';
import 'package:crypto/crypto.dart';

/// Utilidad de seguridad para hashear contraseñas con SHA-256.
/// Equivalente a `util/SecurityUtils.kt` de la versión nativa.
///
/// Nota para defensa oral: en un entorno de producción real se debería usar
/// BCrypt/Argon2 con salt único por usuario en el backend; aquí se mantiene
/// SHA-256 para replicar la lógica local de la UT2 sin exponer texto plano.
class SecurityUtils {
  SecurityUtils._();

  static String hashPassword(String password) {
    final bytes = utf8.encode(password);
    return sha256.convert(bytes).toString();
  }
}
