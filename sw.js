/* MAKAK MANOR 4.0: version-isolated offline app shell, compatible with GitHub Pages subpaths. */
const CACHE='makak-manor-core-v4.0';
const PREFIX='makak-manor-core-';
const REQUIRED=['./index.html','./manifest.webmanifest','./assets/icon.svg','./assets/icon-192.png','./assets/icon-512.png'];
const shell=new URL('./index.html',self.registration.scope).href;
self.addEventListener('install',event=>{
 event.waitUntil(caches.open(CACHE).then(async cache=>{
   await cache.addAll(REQUIRED.map(path=>new URL(path,self.registration.scope).href));
 }).then(()=>self.skipWaiting()));
});
self.addEventListener('activate',event=>{
 event.waitUntil((async()=>{
   const keys=await caches.keys();
   await Promise.all(keys.filter(key=>key.startsWith(PREFIX)&&key!==CACHE).map(key=>caches.delete(key)));
   await self.clients.claim();
 })());
});
self.addEventListener('fetch',event=>{
 const req=event.request;
 if(req.method!=='GET')return;
 const url=new URL(req.url);
 if(url.origin!==self.location.origin||!url.href.startsWith(self.registration.scope))return;
 if(req.mode==='navigate'){
   if(url.pathname!==new URL(self.registration.scope).pathname&&url.pathname!==new URL(shell).pathname)return;
   event.respondWith((async()=>{
     const cached=await (await caches.open(CACHE)).match(shell);if(cached)return cached;
     try{return await fetch(req);}catch(_){return Response.error();}
   })());
 }else{
   event.respondWith((async()=>{
     const cached=await (await caches.open(CACHE)).match(req);
     if(cached)return cached;
     try{return await fetch(req);}catch(_){return Response.error();}
   })());
 }
});
