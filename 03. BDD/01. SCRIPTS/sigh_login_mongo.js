/* =====================================================================
   SIGH_GR5 - LOGIN con MongoDB
   Base de datos : bd_sigh_gr5_mongo
   Ejecutar      : mongosh "mongodb://localhost:27017" sigh_login_mongo.js
   ATENCION      : el script es destructivo, borra y vuelve a crear las
                   colecciones del login (drop) antes de insertar los datos.
   ===================================================================== */

const crypto = require('crypto');
db = db.getSiblingDB('bd_sigh_gr5_mongo');

// Contrasena con PBKDF2-HMAC-SHA256 en el mismo formato que PasswordHasher.java
function hashPassword(password) {
    const iteraciones = 100000;
    const salt = crypto.randomBytes(16);
    const hash = crypto.pbkdf2Sync(password, salt, iteraciones, 32, 'sha256');
    return 'PBKDF2$' + iteraciones + '$' + salt.toString('base64') + '$' + hash.toString('base64');
}

/* ---------- 1. Limpieza ---------- */
['estados', 'personas', 'usuarios', 'recuperaciones_password'].forEach(c => db.getCollection(c).drop());

/* ---------- 2. Colecciones con validacion ($jsonSchema) ---------- */
db.createCollection('estados', {
    validator: { $jsonSchema: {
        bsonType: 'object', required: ['_id', 'descripcion'],
        properties: {
            _id: { enum: ['A', 'I', 'B'], description: 'A=Activo, I=Inactivo, B=Bloqueado' },
            descripcion: { bsonType: 'string' }
        }
    } }
});

db.createCollection('personas', {
    validator: { $jsonSchema: {
        bsonType: 'object', required: ['_id', 'cedula', 'nombres', 'apellidos', 'email'],
        properties: {
            _id: { bsonType: 'string', pattern: '^P[0-9]{5}$' },
            cedula: { bsonType: 'string', pattern: '^[0-9]{10}$' },
            nombres: { bsonType: 'string' },
            apellidos: { bsonType: 'string' },
            email: { bsonType: 'string', pattern: '^.+@.+$' }
        }
    } }
});

db.createCollection('usuarios', {
    validator: { $jsonSchema: {
        bsonType: 'object',
        required: ['_id', 'estado', 'personaCodigo', 'passwordHash', 'fechaCreacion', 'intentosFallidos'],
        properties: {
            _id: { bsonType: 'string', maxLength: 20, description: 'codigo de usuario (login)' },
            estado: { enum: ['A', 'I', 'B'] },
            personaCodigo: { bsonType: 'string' },
            passwordHash: { bsonType: 'string', pattern: '^PBKDF2\\$' },
            fechaCreacion: { bsonType: 'date' },
            fechaModificacion: { bsonType: ['date', 'null'] },
            intentosFallidos: { bsonType: 'int', minimum: 0 }
        }
    } }
});

db.createCollection('recuperaciones_password', {
    validator: { $jsonSchema: {
        bsonType: 'object',
        required: ['usuarioCodigo', 'tokenHash', 'fechaExpiracion', 'usado', 'fechaCreacion'],
        properties: {
            usuarioCodigo: { bsonType: 'string' },
            tokenHash: { bsonType: 'string', minLength: 64, maxLength: 64 },
            fechaExpiracion: { bsonType: 'date' },
            usado: { bsonType: 'bool' },
            fechaCreacion: { bsonType: 'date' }
        }
    } }
});

/* ---------- 3. Indices ---------- */
db.personas.createIndex({ email: 1 }, { unique: true, name: 'ux_personas_email' });
db.personas.createIndex({ cedula: 1 }, { unique: true, name: 'ux_personas_cedula' });
db.usuarios.createIndex({ personaCodigo: 1 }, { unique: true, name: 'ux_usuarios_persona' });
db.recuperaciones_password.createIndex({ tokenHash: 1 }, { unique: true, name: 'ux_recuperacion_token' });
db.recuperaciones_password.createIndex({ usuarioCodigo: 1, fechaCreacion: -1 }, { name: 'ix_recuperacion_usuario_fecha' });
// TTL: MongoDB elimina solo los enlaces con mas de 24 horas de creados
db.recuperaciones_password.createIndex({ fechaCreacion: 1 }, { expireAfterSeconds: 86400, name: 'ttl_recuperacion_24h' });

/* ---------- 4. Datos semilla ---------- */
db.estados.insertMany([
    { _id: 'A', descripcion: 'ACTIVO' },
    { _id: 'I', descripcion: 'INACTIVO' },
    { _id: 'B', descripcion: 'BLOQUEADO' }
]);

db.personas.insertMany([
    { _id: 'P00001', cedula: '1723456784', nombres: 'Administrador', apellidos: 'SIGH',     email: 'admin@monstersalud.test' },
    { _id: 'P00002', cedula: '1734567892', nombres: 'Andy',          apellidos: 'Conterón', email: 'aconteron@monstersalud.test' },
    { _id: 'P00003', cedula: '1712345675', nombres: 'Jonathan',      apellidos: 'Díaz',     email: 'jdiaz@monstersalud.test' },
    { _id: 'P00004', cedula: '1745678902', nombres: 'Estefany',      apellidos: 'Pincha',   email: 'epincha@monstersalud.test' },
    { _id: 'P00005', cedula: '0912345675', nombres: 'Prueba',        apellidos: 'Bloqueo',  email: 'prueba.bloqueo@monstersalud.test' },
    { _id: 'P00006', cedula: '1756789010', nombres: 'Usuario',       apellidos: 'Inactivo', email: 'usuario.inactivo@monstersalud.test' }
]);

const ahora = new Date();
const clave = 'Sigh2026*';
db.usuarios.insertMany([
    { _id: 'admin',            estado: 'A', personaCodigo: 'P00001' },
    { _id: 'aconteron',        estado: 'A', personaCodigo: 'P00002' },
    { _id: 'jdiaz',            estado: 'A', personaCodigo: 'P00003' },
    { _id: 'epincha',          estado: 'A', personaCodigo: 'P00004' },
    { _id: 'prueba.bloqueo',   estado: 'A', personaCodigo: 'P00005' },
    { _id: 'usuario.inactivo', estado: 'I', personaCodigo: 'P00006' }
].map(u => Object.assign(u, {
    passwordHash: hashPassword(clave),
    fechaCreacion: ahora,
    fechaModificacion: null,
    intentosFallidos: NumberInt(0)
})));

/* ---------- 5. Verificacion ---------- */
print('Base: ' + db.getName());
['estados', 'personas', 'usuarios', 'recuperaciones_password']
    .forEach(c => print('  ' + c.padEnd(25) + db.getCollection(c).countDocuments() + ' documentos'));
