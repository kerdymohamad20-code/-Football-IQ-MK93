const {test}=require('node:test');
const assert=require('node:assert/strict');
const {server,rooms}=require('./server');
const raw=require('./web/questions');
test('online rooms, static assets, Android CORS and scores',async()=>{
  await new Promise(resolve=>server.listen(0,'127.0.0.1',resolve));
  const root='http://127.0.0.1:'+server.address().port;
  const api=async(path,data)=>{const r=await fetch(root+'/api/'+path,data?{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(data)}:{});return [r.status,await r.json()]};
  try{
    assert.deepEqual(await (await fetch(root+'/health')).json(),{ok:true});
    for(const path of ['/','/config.js','/questions.js','/sw.js','/manifest.json'])assert.equal((await fetch(root+path)).status,200);
    assert.equal(raw.length,77);assert.ok(raw.every(q=>q[5].image));
    const pre=await fetch(root+'/api/create',{method:'OPTIONS',headers:{Origin:'https://appassets.androidplatform.net','Access-Control-Request-Method':'POST'}});assert.equal(pre.status,204);assert.equal(pre.headers.get('access-control-allow-origin'),'https://appassets.androidplatform.net');
    const [aStatus,a]=await api('create',{name:'MK93'});assert.equal(aStatus,200);
    const [bStatus,b]=await api('join',{name:'Guest',code:a.code});assert.equal(bStatus,200);
    assert.equal((await api('join',{name:'Third',code:a.code}))[0],409);
    const room=rooms.get(a.code);room.start=Date.now()-100;
    const state=async p=>api('state?'+new URLSearchParams({code:p.code,token:p.token}));
    const [,av]=await state(a);const [,bv]=await state(b);assert.equal(av.phase,'playing');assert.deepEqual(av.question,bv.question);assert.ok(!('correct'in av.question));
    assert.equal((await api('answer',{code:a.code,token:a.token,index:0,answer:room.questions[0].correct}))[0],200);
    assert.equal((await api('answer',{code:a.code,token:a.token,index:0,answer:room.questions[0].correct}))[0],409);
    const [,result]=await state(b);assert.equal(result.players[0].score,1);
    const [,invalid]=await api('state?'+new URLSearchParams({code:a.code,token:'invalid'}));assert.ok(invalid.error);
    room.start=Date.now()-76000;assert.equal((await state(a))[1].phase,'done');
  }finally{await new Promise(resolve=>server.close(resolve));}
});
