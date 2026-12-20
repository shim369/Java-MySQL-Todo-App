/* Lottie animation data for BrewTodo. Built in code, so no JSON has to be fetched. */
(() => {
"use strict";
const S = v => ({a:0,k:v});
const A = (frames) => ({a:1,k:frames.map((f,i)=> i<frames.length-1
  ? {t:f[0],s:f[1],o:{x:[.45],y:[0]},i:{x:[.55],y:[1]}}
  : {t:f[0],s:f[1]})});
const C = hex => { const n=parseInt(hex.slice(1),16); return [(n>>16&255)/255,(n>>8&255)/255,(n&255)/255,1]; };
const tr = (o={}) => ({ty:"tr",p:o.p||S([0,0]),a:o.a||S([0,0]),s:o.s||S([100,100]),r:o.r||S(0),o:o.o||S(100),sk:S(0),sa:S(0)});
const fill = c => ({ty:"fl",c:S(C(c)),o:S(100),r:1});
const stroke = (c,w) => ({ty:"st",c:S(C(c)),o:S(100),w:S(w),lc:2,lj:2,ml:4});
const rect = (x,y,w,h,r) => ({ty:"rc",d:1,p:S([x,y]),s:S([w,h]),r:S(r)});
const ell = (x,y,w,h) => ({ty:"el",d:1,p:S([x,y]),s:S([w,h])});
const path = (v,i,o,c=false) => ({ty:"sh",ks:S({v,i:i||v.map(()=>[0,0]),o:o||v.map(()=>[0,0]),c})});
const grp = (items,t) => ({ty:"gr",it:[...items,tr(t)]});
const layer = (ind,shapes,ks={},op=90) => ({ddd:0,ind,ty:4,sr:1,ip:0,op,st:0,bm:0,ao:0,
  ks:{o:ks.o||S(100),r:ks.r||S(0),p:ks.p||S([0,0,0]),a:ks.a||S([0,0,0]),s:ks.s||S([100,100,100])},shapes});

function cupJSON(){
  const op=90, steam = (ind,x,delay) => layer(ind,[
      grp([path([[0,24],[0,0],[0,-24]],[[0,0],[9,9],[-9,9]],[[0,0],[-9,-9],[0,0]]),
           {ty:"tm",s:A([[delay,[0]],[delay+30,[0]],[delay+60,[100]]]),e:A([[delay,[0]],[delay+30,[100]],[delay+60,[100]]]),o:S(0),m:1},
           stroke("#D9772F",4)])
    ],{p:A([[delay,[x,68,0]],[delay+60,[x,52,0]]]),o:A([[delay,[0]],[delay+12,[85]],[delay+48,[85]],[delay+60,[0]]])},op);
  return {v:"5.7.4",fr:30,ip:0,op,w:230,h:190,nm:"cup",ddd:0,assets:[],layers:[
    steam(1,92,0), steam(2,115,15), steam(3,138,30),
    // badge + check (breathes)
    layer(4,[grp([path([[-9,0],[-2,6],[10,-6]]),stroke("#FFFFFF",3.5)]),
             grp([rect(0,0,42,26,6),fill("#D9772F")])],
          {p:S([115,121,0]),s:A([[0,[100,100,100]],[45,[108,108,100]],[90,[100,100,100]]])},op),
    // rim + coffee
    layer(5,[grp([ell(0,0,80,10),fill("#C99A72")]),grp([ell(0,0,106,16),fill("#5B3A2A")])],{p:S([115,86,0])},op),
    // handle
    layer(6,[grp([ell(0,0,30,34),stroke("#2A1C15",9)])],{p:S([170,112,0])},op),
    // body
    layer(7,[grp([rect(0,0,106,72,30),fill("#2A1C15")]),grp([rect(0,-18,106,36,0),fill("#2A1C15")])],{p:S([115,120,0])},op),
    // shadow
    layer(8,[grp([ell(0,0,144,18),fill("#EBD9C6")])],{p:S([115,160,0]),s:A([[0,[100,100,100]],[45,[94,100,100]],[90,[100,100,100]]])},op)
  ]};
}

function trashJSON(){
  const op=60;
  return {v:"5.7.4",fr:30,ip:0,op,w:96,h:96,nm:"trash",ddd:0,assets:[],layers:[
    // lid (hinge at right)
    layer(1,[grp([path([[-20,0],[20,0]]),stroke("#C2453A",4)]),
             grp([path([[-7,-1],[-7,-7],[7,-7],[7,-1]]),stroke("#C2453A",4)])],
      {p:S([68,34,0]),a:S([20,0,0]),
       r:A([[0,[0]],[10,[-28]],[18,[-18]],[26,[-28]],[40,[0]],[60,[0]]])},op),
    // can
    layer(2,[grp([path([[-15,2],[-12,34],[12,34],[15,2]]),stroke("#C2453A",4)]),
             grp([path([[-5,8],[-5,26]]),stroke("#C2453A",3.5)]),
             grp([path([[5,8],[5,26]]),stroke("#C2453A",3.5)])],
      {p:S([48,74,0]),a:S([0,34,0]),
       r:A([[0,[0]],[30,[0]],[36,[-6]],[42,[5]],[48,[-2]],[54,[0]],[60,[0]]])},op)
  ]};
}

window.brewAnimations = {cup: cupJSON, trash: trashJSON};
})();
