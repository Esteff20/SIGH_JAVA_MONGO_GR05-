/* =====================================================================
   SIGH_GR5 - CRUD DE DEPARTAMENTOS con MongoDB
   Base de datos : bd_sigh_gr5_mongo (la misma del login)
   Ejecutar      : mongosh "mongodb://localhost:27017" sigh_departamentos_mongo.js
   Requisito     : antes debe ejecutarse sigh_login_mongo.js (usuarios del login)
   ATENCION      : el script es destructivo solo para departamentos y cargos:
                   borra y vuelve a crear esas dos colecciones (drop).
   Equivalencia  : PEDEP_DEPAR -> departamentos, PECAR_CARGO -> cargos
   ===================================================================== */

db = db.getSiblingDB('bd_sigh_gr5_mongo');

/* ---------- 1. Limpieza ---------- */
['cargos', 'departamentos'].forEach(c => db.getCollection(c).drop());

/* ---------- 2. Colecciones con validacion ($jsonSchema) ---------- */
// departamentos: _id = codigo del departamento (PEDEP_CODIGO CHAR(3))
db.createCollection('departamentos', {
    validator: { $jsonSchema: {
        bsonType: 'object',
        required: ['_id', 'descripcion'],
        additionalProperties: false,
        properties: {
            _id: { bsonType: 'string', pattern: '^[A-Z0-9]{3}$',
                   description: 'codigo de 3 letras mayusculas o numeros' },
            descripcion: { bsonType: 'string', minLength: 3, maxLength: 50,
                           description: 'PEDEP_DESCRI VARCHAR(50)' }
        }
    } }
});

// cargos: cada cargo pertenece a un departamento (PECAR_CARGO). Solo se usa para
// impedir que se elimine un departamento que todavia tiene cargos.
db.createCollection('cargos', {
    validator: { $jsonSchema: {
        bsonType: 'object',
        required: ['departamentoCodigo', 'codigo', 'descripcion'],
        properties: {
            departamentoCodigo: { bsonType: 'string', pattern: '^[A-Z0-9]{3}$' },
            codigo: { bsonType: 'string', pattern: '^[A-Z0-9]{3}$' },
            descripcion: { bsonType: 'string', minLength: 3, maxLength: 50 }
        }
    } }
});

/* ---------- 3. Indices ---------- */
// Clave compuesta del cargo (PEDEP_CODIGO + PECAR_CODIGO) y busqueda por departamento
db.cargos.createIndex({ departamentoCodigo: 1, codigo: 1 }, { unique: true, name: 'ux_cargos_depar_codigo' });

/* ---------- 4. Datos semilla (los mismos del DML de SQL Server) ---------- */
db.departamentos.insertMany([
    { _id: 'ADM', descripcion: 'Administración' },
    { _id: 'CDG', descripcion: 'Cardiología' },
    { _id: 'PED', descripcion: 'Pediatría' },
    { _id: 'UCI', descripcion: 'Unidad de Cuidados Intensivos' },
    { _id: 'URG', descripcion: 'Urgencias' }
]);

db.cargos.insertMany([
    { departamentoCodigo: 'ADM', codigo: 'DIR', descripcion: 'Director administrativo' },
    { departamentoCodigo: 'ADM', codigo: 'SEC', descripcion: 'Secretaria' },
    { departamentoCodigo: 'ADM', codigo: 'SIS', descripcion: 'Analista de sistemas' },
    { departamentoCodigo: 'CDG', codigo: 'CAR', descripcion: 'Cardiólogo' },
    { departamentoCodigo: 'PED', codigo: 'PDT', descripcion: 'Pediatra' },
    { departamentoCodigo: 'UCI', codigo: 'INT', descripcion: 'Médico intensivista' },
    { departamentoCodigo: 'URG', codigo: 'ENF', descripcion: 'Enfermero de urgencias' }
]);

/* ---------- 5. Verificacion ---------- */
print('Base: ' + db.getName());
['departamentos', 'cargos']
    .forEach(c => print('  ' + c.padEnd(25) + db.getCollection(c).countDocuments() + ' documentos'));
