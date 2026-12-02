#!/usr/bin/env bash
set -euo pipefail
BASE=http://localhost:8080

J() { node -e "let s='';process.stdin.on('data',d=>s+=d).on('end',()=>{const j=JSON.parse(s);console.log(eval(process.argv[1]))})" "$1"; }

echo "== auth =="
LOGIN=$(curl -s -X POST "$BASE/api/auth/login" -H 'Content-Type: application/json' \
  -d '{"email":"admin@lexpay.com","password":"Admin@123"}')
TOKEN=$(printf '%s' "$LOGIN" | J "j.token")
echo "login: user=$(printf '%s' "$LOGIN" | J "j.user.email") superAdmin=$(printf '%s' "$LOGIN" | J "j.user.superAdmin")"
AUTH="Authorization: Bearer $TOKEN"

echo "unauth dashboard http: $(curl -s -o /dev/null -w '%{http_code}' "$BASE/api/dashboard")"

echo "== catalog =="
echo "task-scales: $(curl -s -H "$AUTH" "$BASE/api/task-scales" | J "j.length") scales"
TYPES=$(curl -s -H "$AUTH" "$BASE/api/client-types")
TYPE_ID=$(printf '%s' "$TYPES" | J "j[0].id")
echo "client-types: $(printf '%s' "$TYPES" | J "j.length") (first id=$TYPE_ID name=$(printf '%s' "$TYPES" | J "j[0].name"))"

echo "== create client + lawyer =="
CLIENT=$(curl -s -X POST "$BASE/api/clients" -H "$AUTH" -H 'Content-Type: application/json' -d "{
  \"clientName\":\"Acme Holdings Ltd\",\"email\":\"legal@acme.test\",\"phoneNumber\":\"+260955000111\",
  \"address\":\"1 Cairo Road\",\"clientTypeId\":$TYPE_ID,\"status\":\"ACTIVE\",\"lawFirmId\":1}")
CLIENT_ID=$(printf '%s' "$CLIENT" | J "j.id")
echo "client: id=$CLIENT_ID code=$(printf '%s' "$CLIENT" | J "j.clientCode")"

LAWYER=$(curl -s -X POST "$BASE/api/lawyers" -H "$AUTH" -H 'Content-Type: application/json' -d '{
  "name":"Jane Advocate","experienceLevel":"5 years","email":"jane@lexpay.test","phone":"+260955000222",
  "specialization":["Litigation"],"status":"ACTIVE","lawFirmId":1}')
LAWYER_ID=$(printf '%s' "$LAWYER" | J "j.id")
echo "lawyer: id=$LAWYER_ID name=$(printf '%s' "$LAWYER" | J "j.name")"

SCALES=$(curl -s -H "$AUTH" "$BASE/api/task-scales")
SCALE_ID=$(printf '%s' "$SCALES" | J "j.find(s=>s.code==='instructions').id")
SUB_ID=$(printf '%s' "$SCALES" | J "j.find(s=>s.code==='instructions').subTasks.find(t=>t.code==='2.01').id")
echo "scale instructions id=$SCALE_ID sub 2.01 id=$SUB_ID"

echo "== bill create (2h x 1000, VAT 16%) =="
BILL=$(curl -s -X POST "$BASE/api/bills" -H "$AUTH" -H 'Content-Type: application/json' -d "{
  \"clientId\":$CLIENT_ID,\"caseTitle\":\"Acme v Zulu\",\"caseParties\":\"Acme Holdings v Zulu Transport\",
  \"status\":\"DRAFT\",\"assignedLawyerId\":$LAWYER_ID,\"billDate\":\"2026-12-01\",\"dueDate\":\"2026-12-31\",
  \"tasks\":[{\"lawyerId\":$LAWYER_ID,\"taskScaleId\":$SCALE_ID,\"subTaskId\":$SUB_ID,\"hours\":2,\"hourlyRate\":1000,\"datePerformed\":\"2026-12-01\"}],
  \"lawFirmId\":1}")
BILL_ID=$(printf '%s' "$BILL" | J "j.id")
echo "bill: id=$BILL_ID case=$(printf '%s' "$BILL" | J "j.caseNumber") subtotal=$(printf '%s' "$BILL" | J "j.subtotal") tax=$(printf '%s' "$BILL" | J "j.tax") total=$(printf '%s' "$BILL" | J "j.total")"

echo "next case number: $(curl -s -H "$AUTH" "$BASE/api/bills/next-case-number?lawFirmId=1" | J "j.caseNumber")"

echo "== communications preview (fixed 2467) =="
COMM_SCALE=$(printf '%s' "$SCALES" | J "j.find(s=>s.code==='communications').id")
COMM_SUB=$(printf '%s' "$SCALES" | J "j.find(s=>s.code==='communications').subTasks.find(t=>t.code==='8.01').id")
curl -s -X POST "$BASE/api/bills/preview" -H "$AUTH" -H 'Content-Type: application/json' -d "{
  \"clientId\":$CLIENT_ID,\"caseTitle\":\"Preview\",\"caseParties\":\"A v B\",\"billDate\":\"2026-12-01\",\"dueDate\":\"2026-12-31\",
  \"tasks\":[{\"lawyerId\":$LAWYER_ID,\"taskScaleId\":$COMM_SCALE,\"subTaskId\":$COMM_SUB,\"datePerformed\":\"2026-12-01\"}]}" \
  | node -e "let s='';process.stdin.on('data',d=>s+=d).on('end',()=>{const j=JSON.parse(s);console.log('preview comm: subtotal='+j.subtotal+' tax='+j.tax+' total='+j.total+' taskAmount='+j.tasks[0].amount)})"

echo "== transactions -> PARTIAL then PAID =="
curl -s -X POST "$BASE/api/transactions" -H "$AUTH" -H 'Content-Type: application/json' -d "{
  \"billId\":$BILL_ID,\"amountPaid\":1000,\"paymentDate\":\"2026-12-02\",\"paymentMethod\":\"CASH\"}" \
  | node -e "let s='';process.stdin.on('data',d=>s+=d).on('end',()=>{const j=JSON.parse(s);console.log('tx1: ref='+j.transactionRef+' amount='+j.amountPaid)})"
echo "bill status after 1000: $(curl -s -H "$AUTH" "$BASE/api/bills/$BILL_ID" | J "j.status")"
curl -s -X POST "$BASE/api/transactions" -H "$AUTH" -H 'Content-Type: application/json' -d "{
  \"billId\":$BILL_ID,\"amountPaid\":1320,\"paymentDate\":\"2026-12-02\",\"paymentMethod\":\"BANK_TRANSFER\"}" > /dev/null
echo "bill status after 2320: $(curl -s -H "$AUTH" "$BASE/api/bills/$BILL_ID" | J "j.status")"
echo "paid bills count: $(curl -s -H "$AUTH" "$BASE/api/bills?status=PAID" | J "j.totalElements")"

echo "== calendar =="
EVENT=$(curl -s -X POST "$BASE/api/calendar/events" -H "$AUTH" -H 'Content-Type: application/json' -d "{
  \"eventTitle\":\"First hearing\",\"eventColor\":\"bg-blue\",\"startDate\":\"2026-12-10T09:00:00\",\"endDate\":\"2026-12-10T10:00:00\",
  \"description\":\"Mention\",\"billId\":$BILL_ID,\"lawFirmId\":1}")
echo "event: id=$(printf '%s' "$EVENT" | J "j.id") case=$(printf '%s' "$EVENT" | J "j.caseNumber") firm=$(printf '%s' "$EVENT" | J "j.lawFirmName")"
echo "calendar events: $(curl -s -H "$AUTH" "$BASE/api/calendar/events" | J "j.length")"

echo "== dashboard + export =="
echo "dashboard: $(curl -s -H "$AUTH" "$BASE/api/dashboard" | node -e "let s='';process.stdin.on('data',d=>s+=d).on('end',()=>{const j=JSON.parse(s);console.log('clients='+j.totalClients+' lawyers='+j.totalLawyers+' bills='+j.totalBills+' byStatus='+JSON.stringify(j.billsByStatus))})")"
echo "export bills: $(curl -s -X POST "$BASE/api/bills/export" -H "$AUTH" | J "j.length")"

echo "== firm admin restrictions =="
WLOGIN=$(curl -s -X POST "$BASE/api/auth/login" -H 'Content-Type: application/json' -d '{"email":"wayne@lexpay.com","password":"secret"}')
WTOKEN=$(printf '%s' "$WLOGIN" | J "j.token")
echo "wayne law-firms http: $(curl -s -o /dev/null -w '%{http_code}' -H "Authorization: Bearer $WTOKEN" "$BASE/api/law-firms")"
echo "wayne dashboard: $(curl -s -H "Authorization: Bearer $WTOKEN" "$BASE/api/dashboard" | J "'bills='+j.totalBills")"
