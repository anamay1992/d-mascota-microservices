#!/usr/bin/env bash
# Prueba de punta a punta de la API de D Mascota.
# Uso:  bash pruebas-api.sh                       (local)
#       bash pruebas-api.sh https://clientes.up.railway.app https://citas.up.railway.app   (nube)
C=${1:-http://localhost:8081}
T=${2:-http://localhost:8082}
OK=0; FAIL=0
U=$(date +%s)

check() { # nombre, codigo_esperado, metodo, url, [json]
  local body code
  body=$(curl -s -w $'\n%{http_code}' -X "$3" "$4" -H 'Content-Type: application/json' ${5:+-d "$5"})
  code=${body##*$'\n'}; body=${body%$'\n'*}
  if [ "$code" = "$2" ]; then OK=$((OK+1)); echo "OK    [$code] $1"
  else FAIL=$((FAIL+1)); echo "FALLA [$code, esperado $2] $1 -> $body"; fi
  LAST=$body
}
id_de() { echo "$1" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2; }

echo "== Salud"
check "clientes-mascotas-service arriba" 200 GET "$C/actuator/health"
check "citas-service arriba"             200 GET "$T/actuator/health"

echo "== Clientes"
check "crear cliente"            201 POST "$C/api/clientes" "{\"dni\":\"8$U\",\"nombreCompleto\":\"Cliente Prueba\",\"telefono\":\"987654321\",\"email\":\"c$U@test.com\",\"direccion\":\"Av. Test 123\"}"
D=$(id_de "$LAST")
check "DNI duplicado -> 409"     409 POST "$C/api/clientes" "{\"dni\":\"8$U\",\"nombreCompleto\":\"Dup\",\"telefono\":\"1\",\"email\":\"d$U@test.com\"}"
check "correo duplicado -> 409"  409 POST "$C/api/clientes" "{\"dni\":\"7$U\",\"nombreCompleto\":\"Dup\",\"telefono\":\"1\",\"email\":\"c$U@test.com\"}"
check "datos invalidos -> 400"   400 POST "$C/api/clientes" '{"dni":"","nombreCompleto":"","telefono":"","email":"no-es-correo"}'
check "listar clientes"          200 GET  "$C/api/clientes"
check "obtener cliente"          200 GET  "$C/api/clientes/$D"
check "cliente inexistente -> 404" 404 GET "$C/api/clientes/99999999"

echo "== Mascotas"
check "crear mascota"            201 POST "$C/api/mascotas" "{\"duenoId\":$D,\"nombre\":\"Rocky\",\"especie\":\"PERRO\",\"raza\":\"Mestizo\",\"pesoKg\":12.5}"
M=$(id_de "$LAST")
check "mascota sin dueno -> 400" 400 POST "$C/api/mascotas" '{"nombre":"X","especie":"GATO"}'
check "dueno inexistente -> 404" 404 POST "$C/api/mascotas" '{"duenoId":99999999,"nombre":"X","especie":"GATO"}'
check "obtener mascota"          200 GET  "$C/api/mascotas/$M"
check "mascotas por dueno"       200 GET  "$C/api/mascotas/dueno/$D"
check "mascotas de dueno inexistente -> 404" 404 GET "$C/api/mascotas/dueno/99999999"

echo "== Citas"
F="2030-$(printf %02d $((U%12+1)))-$(printf %02d $((U%28+1)))T$(printf %02d $((U%10+8))):$(printf %02d $((U%60)))"
check "crear cita"               201 POST "$T/api/citas" "{\"mascotaId\":$M,\"fechaHora\":\"$F\",\"motivo\":\"Vacunacion\",\"veterinario\":\"Dr. Quispe\"}"
CI=$(id_de "$LAST")
echo "$LAST" | grep -q "\"duenoId\":$D" && { OK=$((OK+1)); echo "OK    la cita toma el dueno desde clientes-mascotas-service"; } || { FAIL=$((FAIL+1)); echo "FALLA la cita no tiene el dueno correcto"; }
check "mismo horario -> 409"     409 POST "$T/api/citas" "{\"mascotaId\":$M,\"fechaHora\":\"$F\",\"motivo\":\"Choque\"}"
check "fecha pasada -> 400"      400 POST "$T/api/citas" "{\"mascotaId\":$M,\"fechaHora\":\"2020-01-01T10:00\",\"motivo\":\"Pasado\"}"
check "mascota inexistente -> 404" 404 POST "$T/api/citas" '{"mascotaId":99999999,"fechaHora":"2031-01-01T10:00","motivo":"X"}'
check "cita sin motivo -> 400"   400 POST "$T/api/citas" "{\"mascotaId\":$M,\"fechaHora\":\"2031-01-01T10:00\",\"motivo\":\"\"}"
check "listar citas"             200 GET  "$T/api/citas"
check "obtener cita"             200 GET  "$T/api/citas/$CI"
check "confirmar cita"           200 PATCH "$T/api/citas/$CI/estado" '{"estado":"confirmada"}'
check "estado invalido -> 400"   400 PATCH "$T/api/citas/$CI/estado" '{"estado":"VOLANDO"}'
check "estado vacio -> 400"      400 PATCH "$T/api/citas/$CI/estado" '{}'
check "filtrar por estado"       200 GET  "$T/api/citas?estado=CONFIRMADA"
check "eliminar cita"            204 DELETE "$T/api/citas/$CI"
check "cita eliminada -> 404"    404 GET  "$T/api/citas/$CI"

echo
echo "Resultado: $OK correctas, $FAIL fallidas"
[ "$FAIL" = 0 ]
