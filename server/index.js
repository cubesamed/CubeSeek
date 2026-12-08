import express from 'express';import cors from 'cors';import {Innertube} from 'youtubei.js';
const app=express();app.use(cors());
let ytp;const yt=()=>ytp||(ytp=Innertube.create());
const T=x=>x?.text??(typeof x==='string'?x:'');
const img=(a,n=600)=>{const x=a?.thumbnails||a;const u=Array.isArray(x)&&x.length?x[x.length-1].url||'':'';return u.replace(/=w\d+-h\d+[^&]*$/,`=w${n}-h${n}-l90-rj`)};
const kind=id=>/^MPRE/.test(id)?'album':/^UC/.test(id)?'artist':/^[\w-]{11}$/.test(id||'')?'song':'other';
const map=i=>{const id=i.id||i.video_id||i.endpoint?.payload?.browseId||i.endpoint?.payload?.videoId||'';
  return {id,kind:kind(id),title:T(i.title)||i.name||'',sub:(i.artists||[]).map(a=>a.name).join(', ')||T(i.subtitle)||T(i.author)||'',year:i.year||'',thumb:img(i.thumbnails||i.thumbnail),dur:i.duration?.seconds||0,vt:i.item_type||''}};
const fail=(s,e)=>{console.error(e);s.status(500).json({error:String(e?.message||e)})};
app.get('/api/search',async(q,s)=>{try{
  const m=await yt(),term=q.query.q||'';
  const flat=r=>(r.contents||[]).flatMap(sh=>(sh.contents||[]).map(map)).filter(x=>x.title);
  const [g,sg]=await Promise.all([m.music.search(term),m.music.search(term,{type:'song'}).catch(()=>null)]);
  const all=flat(g),songs=(sg?flat(sg):all).filter(x=>x.kind==='song'&&x.vt!=='video');
  s.json({artists:all.filter(x=>x.kind==='artist').slice(0,4),songs});
}catch(e){fail(s,e)}});
app.get('/api/artist/:id',async(q,s)=>{try{
  const a=await (await yt()).music.getArtist(q.params.id),h=a.header||{};
  const sections=(a.sections||[]).map(sh=>({title:T(sh.header?.title)||T(sh.title),items:(sh.contents||[]).map(map).filter(x=>x.title&&x.kind!=='other'&&x.vt!=='video')})).filter(x=>x.items.length);
  s.json({name:T(h.title),about:T(h.description),thumb:img(h.thumbnails||h.thumbnail,1000),sections});
}catch(e){fail(s,e)}});
app.get('/api/album/:id',async(q,s)=>{try{
  const al=await (await yt()).music.getAlbum(q.params.id),h=al.header||{};
  s.json({title:T(h.title),year:h.year||'',thumb:img(h.thumbnails||h.thumbnail),tracks:(al.contents||[]).map(map).filter(x=>x.kind==='song')});
}catch(e){fail(s,e)}});
app.listen(process.env.PORT||3000,()=>console.log('CubeSeek server running'));
