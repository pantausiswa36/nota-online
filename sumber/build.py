import json,base64
b=lambda f:base64.b64encode(open(f,'rb').read()).decode()
man=json.load(open('manifest.json'));man['start_url']='/'
for i in man['icons']:i['src']='/'+i['src']
js='const PAGE=%s;\nconst MAN=%s;\nconst ICON={"/icon-192.png":"%s","/icon-512.png":"%s"};\n'%(json.dumps(open('page.html').read()),json.dumps(json.dumps(man)),b('icon-192.png'),b('icon-512.png'))
js+='''const res=(b,t,s=200)=>new Response(b,{status:s,headers:{'content-type':t}});
export default{async fetch(req,env){
const p=new URL(req.url).pathname,m=p.match(/^\\/api\\/n(?:\\/(\\w+))?$/);
if(m){
 if(req.method==='GET'&&m[1]){const v=await env.NOTA.get(m[1]);return v?res(v,'application/json'):res('{}','application/json',404)}
 if(req.method==='POST'){
  if(!env.PIN||req.headers.get('x-pin')!==encodeURIComponent(env.PIN))return res('PIN salah','text/plain',401);
  const body=await req.text();if(body.length>200000)return res('Terlalu besar','text/plain',413);
  const id=m[1]||crypto.randomUUID().replace(/-/g,'').slice(0,16);
  await env.NOTA.put(id,body);return res(JSON.stringify({id}),'application/json')}
 return res('','text/plain',405)}
if(p==='/manifest.json')return res(MAN,'application/manifest+json');
if(p==='/sw.js')return res("self.addEventListener('fetch',()=>{})",'text/javascript');
if(ICON[p])return res(Uint8Array.from(atob(ICON[p]),c=>c.charCodeAt(0)),'image/png');
return res(PAGE,'text/html;charset=utf-8')}};
'''
open('/mnt/user-data/outputs/worker.js','w').write(js)
