/// Roles de usuario del dominio (equivalente a `model/Rol.kt`).
enum UserRole {
  admin('admin', 'Administrador'),
  usuarioNormal('usuario_normal', 'Usuario estándar'),
  usuarioPremium('usuario_premium', 'Usuario premium');

  const UserRole(this.code, this.displayName);
  final String code;
  final String displayName;

  bool get hasUnlimitedRecipes =>
      this == UserRole.admin || this == UserRole.usuarioPremium;

  static UserRole fromCode(String? code) {
    return UserRole.values.firstWhere(
      (role) => role.code == code,
      orElse: () => UserRole.usuarioNormal,
    );
  }
}

/// Modelo de usuario con control de intentos fallidos y bloqueo temporal.
/// Equivalente a `User` + `UserEntity` de la versión nativa.
class AppUser {
  const AppUser({
    required this.id,
    required this.name,
    required this.email,
    required this.passwordHash,
    required this.role,
    this.loginAttempts = 0,
    this.unblockTimeMillis = 0,
  });

  final String id;
  final String name;
  final String email;
  final String passwordHash;
  final UserRole role;
  final int loginAttempts;
  final int unblockTimeMillis;

  /// Iniciales para el avatar circular (p. ej. "Lucía Martín" → "LM").
  String get initials {
    final parts = name.trim().split(RegExp(r'\s+'));
    if (parts.isEmpty || parts.first.isEmpty) return 'U';
    if (parts.length == 1) {
      return parts.first.substring(0, parts.first.length >= 2 ? 2 : 1).toUpperCase();
    }
    return '${parts.first[0]}${parts[1][0]}'.toUpperCase();
  }

  AppUser copyWith({
    String? id,
    String? name,
    String? email,
    String? passwordHash,
    UserRole? role,
    int? loginAttempts,
    int? unblockTimeMillis,
  }) {
    return AppUser(
      id: id ?? this.id,
      name: name ?? this.name,
      email: email ?? this.email,
      passwordHash: passwordHash ?? this.passwordHash,
      role: role ?? this.role,
      loginAttempts: loginAttempts ?? this.loginAttempts,
      unblockTimeMillis: unblockTimeMillis ?? this.unblockTimeMillis,
    );
  }

  factory AppUser.fromJson(Map<String, dynamic> json) {
    return AppUser(
      id: (json['id'] as String?) ?? '',
      name: (json['name'] as String?) ?? '',
      email: (json['email'] as String?) ?? '',
      passwordHash: (json['passwordHash'] as String?) ?? '',
      role: UserRole.fromCode(json['role'] as String?),
      loginAttempts: (json['loginAttempts'] as num?)?.toInt() ?? 0,
      unblockTimeMillis: (json['unblockTimeMillis'] as num?)?.toInt() ?? 0,
    );
  }

  Map<String, dynamic> toJson() => {
        'id': id,
        'name': name,
        'email': email,
        'passwordHash': passwordHash,
        'role': role.code,
        'loginAttempts': loginAttempts,
        'unblockTimeMillis': unblockTimeMillis,
      };
}
