// Orthographic Blockbench preview. Row-major 3x3 matrices, Y up, front at -Z.
'use strict';
async function createStudio(canvas, assets) {
  const gl=canvas.getContext('webgl',{antialias:true,alpha:true,preserveDrawingBuffer:true});
  if(!gl) throw new Error('浏览器无法启用 WebGL，请打开 README 中的静态预览。');
  const rad=Math.PI/180, zero=[0,0,0], one=[1,1,1], I=[1,0,0,0,1,0,0,0,1];
  const add=(a,b)=>a.map((x,i)=>x+b[i]), sub=(a,b)=>a.map((x,i)=>x-b[i]);
  const tr=m=>[m[0],m[3],m[6],m[1],m[4],m[7],m[2],m[5],m[8]];
  const mv=(m,[x,y,z])=>[m[0]*x+m[1]*y+m[2]*z,m[3]*x+m[4]*y+m[5]*z,m[6]*x+m[7]*y+m[8]*z];
  const mul=(a,b)=>tr([0,1,2].flatMap(j=>mv(a,[b[j],b[3+j],b[6+j]])));
  function rot([x,y,z]){
    const a=Math.cos(x*rad),b=Math.sin(x*rad),c=Math.cos(y*rad),d=Math.sin(y*rad),e=Math.cos(z*rad),f=Math.sin(z*rad);
    return [e*c,e*d*b-f*a,e*d*a+f*b, f*c,f*d*b+e*a,f*d*a-e*b,-d,c*b,c*a];
  }
  const prog=gl.createProgram();
  function shader(type,source){
    const s=gl.createShader(type);gl.shaderSource(s,source);gl.compileShader(s);
    if(!gl.getShaderParameter(s,gl.COMPILE_STATUS))throw new Error(gl.getShaderInfoLog(s));
    gl.attachShader(prog,s);
  }
  shader(gl.VERTEX_SHADER,[
    'precision highp float;attribute vec3 pos,normal;attribute vec2 uv;',
    'uniform mat3 M,R;uniform vec3 T;uniform vec2 pixel;',
    'varying vec2 coord;varying vec3 n;',
    'void main(){vec3 p=M*pos+T; gl_Position=vec4(p.xy*pixel,-p.z*min(pixel.x,pixel.y)*.25,1.); n=R*normal;coord=uv;}'
  ].join('\n'));
  shader(gl.FRAGMENT_SHADER,[
    'precision highp float; varying vec3 n;varying vec2 coord;uniform sampler2D atlas; uniform float surface;',
    'float peak(float v){return max(0.,1.-v*v);}',
    'void main(){vec3 v=normalize(n);',
    'if(surface>2.5){float f=max(0.,1.-dot(coord,coord));gl_FragColor=vec4(.31,.19,.08,.22*f*f);return;}',
    'if(surface>1.5){if(v.z<-.01)discard;float d=max(0.,v.z), r=1.-d;',
    'float shine=max(peak((d-.43)*7.)*peak((v.x+.37)*1.8)*clamp(v.y*3.,0.,1.),peak((v.x-.54)*5.5)*peak((v.y-.49+.55*(v.x-.54))*8.));',
    'float gold=max(peak(d*5.),peak((v.y+.86)*9.)*r);',
    'gl_FragColor=vec4(1.,min(1.,.635+.196*gold+.416*shine),min(1.,.102+.231*gold+shine),min(.97,.0627+.608*r*r+.353*gold+.843*shine));return;}',
    'vec4 c=texture2D(atlas,coord);if(c.a<.5)discard;',
    'float a=clamp(.787+.229*v.y+.16*v.z-.067*v.x+.04*max(0.,v.y),.605,1.088);',
    'float k=surface>.5?(.956+.037*v.z+.016*v.y):a;',
    'gl_FragColor=vec4(c.rgb*vec3(k+.04*max(0.,1.-k),k,k-.095*max(0.,1.-k)),1.);}'
  ].join('\n'));
  gl.linkProgram(prog);
  if(!gl.getProgramParameter(prog,gl.LINK_STATUS))throw new Error(gl.getProgramInfoLog(prog));
  gl.useProgram(prog);
  const U={};
  for(const key of ['M','R','T','pixel','surface'])U[key]=gl.getUniformLocation(prog,key);
  const vertices=[],triangle=[0,1,2,0,2,3];
  const sides=[
    [[0,0,-1],[3,2,0,1]],[[0,0,1],[6,7,5,4]],[[1,0,0],[7,3,1,5]],
    [[-1,0,0],[2,6,4,0]],[[0,1,0],[2,3,7,6]],[[0,-1,0],[4,5,1,0]]
  ];
  function cube([lo,hi,pivot,r,uv],width) {
    const matrix=rot(r),points=[];
    for(let i=0;i<8;i++){
      const v=lo.map((x,k)=>i&(1<<k)?hi[k]:x);
      points.push(add(pivot,mv(matrix,sub(v,pivot))));
    }
    sides.forEach(([norm,corners],s)=>{
      const normal=mv(matrix,norm), [l,t,r,b]=uv[s], u=[l,r,r,l],v=[t,t,b,b];
      for(const j of triangle)vertices.push(...points[corners[j]],...normal,u[j]/width,v[j]/width);
    });
  }
  const start=()=>vertices.length/8;
  for(const i of triangle)vertices.push(i===1||i===2?1:-1,i>=2?1:-1,0,0,0,1,i===1||i===2?1:-1,i>=2?1:-1);
  for(const a of Object.values(assets)){
    const img=new Image();img.src=a.atlas;await img.decode();
    a.tex=gl.createTexture();gl.bindTexture(gl.TEXTURE_2D,a.tex);
    for(const p of [gl.TEXTURE_MIN_FILTER,gl.TEXTURE_MAG_FILTER])gl.texParameteri(gl.TEXTURE_2D,p,gl.NEAREST);
    for(const p of [gl.TEXTURE_WRAP_S,gl.TEXTURE_WRAP_T])gl.texParameteri(gl.TEXTURE_2D,p,gl.CLAMP_TO_EDGE);
    gl.texImage2D(gl.TEXTURE_2D,0,gl.RGBA,gl.RGBA,gl.UNSIGNED_BYTE,img);
    a.parts=a.bones.map(([name,parent,pivot,r,cubes])=>{
      const first=start();for(const c of cubes)cube(c,a.width);
      const face=/^(expr_|face$|chin$|cd_|cm_|cn_|cf_|ck_|cry_|sad_|anger_|annoyed_|angry_|smile_|joy_|near_cry_|pout_)/.test(name);
      return {name,parent,pivot,r,first,size:start()-first,skin:face?1:0};
    });
    if(a.shell.length){
      const [verts,polys]=a.shell;
      a.glass=start();
      for(const f of polys)for(const i of f.length===3?[0,1,2]:triangle){
        const p=verts[f[i]];
        vertices.push(...p,...sub(p,[0,8,0]),0,0);
      }
      a.glassN=start()-a.glass;
    }
  }
  const buffer=gl.createBuffer();gl.bindBuffer(gl.ARRAY_BUFFER,buffer);
  gl.bufferData(gl.ARRAY_BUFFER,new Float32Array(vertices),gl.STATIC_DRAW);vertices.length=0;
  for(const [key,count,offset] of [['pos',3,0],['normal',3,12],['uv',2,24]]){
    const l=gl.getAttribLocation(prog,key);gl.enableVertexAttribArray(l);gl.vertexAttribPointer(l,count,gl.FLOAT,false,32,offset);
  }
  gl.enable(gl.DEPTH_TEST);gl.depthFunc(gl.LEQUAL);gl.enable(gl.BLEND);
  gl.blendFuncSeparate(gl.SRC_ALPHA,gl.ONE_MINUS_SRC_ALPHA,gl.ONE,gl.ONE_MINUS_SRC_ALPHA);
  function sample(f,t,rest){
    if(!f)return rest;
    const n=f.length-1;
    if(t<=f[0][0])return f[0].slice(1,4);
    if(t>=f[n][0])return f[n].slice(1,4);
    let i=0;while(i<n-1&&f[i+1][0]<t)i++;
    const p=f[Math.max(i-1,0)],q=f[i],r=f[i+1],s=f[Math.min(n,i+2)];
    const u=(t-q[0])/(r[0]-q[0]);
    return [1,2,3].map(k=>{
      const a=p[k],b=q[k],c=r[k],d=s[k];
      return q[4]?b+u*(c-b):b+.5*u*(c-a+u*(2*a-5*b+4*c-d+u*(3*(b-c)+d-a)));
    });
  }
  function visible(n,options){
    if(n.startsWith('expr_'))return n==='expr_'+options.face||(n==='expr_cn_near_cry'&&options.face==='co_tears');
    if(n==='sad_common')return ['near_cry','pout'].includes(options.face);
    if(n==='anger_common')return ['angry','annoyed'].includes(options.face);
    if(n==='cat_ears')return options.ears;
    if(n==='scarf'||n==='lock_draped')return options.scarf;
    if(n.startsWith('ends_free_'))return !options.scarf;
    if(n==='foot'||n==='pad_l'||n==='pad_r')return options.feet;
    return true;
  }
  function send(B,R,T,material,first,count){
    gl.uniformMatrix3fv(U.M,false,tr(B));gl.uniformMatrix3fv(U.R,false,tr(R));
    gl.uniform3fv(U.T,T);gl.uniform1f(U.surface,material);gl.drawArrays(gl.TRIANGLES,first,count);
  }
  function draw(v){
    const {id,yaw,pitch,x,y,size,time,clip}=v,a=assets[id],A=yaw*rad,B=pitch*rad;
    const c=Math.cos(A),s=Math.sin(A),p=Math.cos(B),q=Math.sin(B);
    const cam=[-c,0,-s,-s*q,p,c*q,s*p,q,-c*p], focus=[0,id==='egg'||id==='baby'?8:(v.ears?10.8:10),0];
    const base=cam.map(k=>k*size),origin=sub([x,y,0],mv(base,focus));
    const pose=a.clips[clip],tracks=pose?pose[2]:{},world=[];
    const drop=(!v.feet&&!['rock_40','rock','lay'].includes(clip)&&id!=='baby')?1.75:0;
    gl.bindTexture(gl.TEXTURE_2D,a.tex);
    const blink=a.clips.blink_once;
    const wink=blink&&v.blink&&!clip.startsWith('blink')&&time>0?blink[2]:null;
    for(const b of a.parts){
      const parent=world[b.parent];
      if(parent===null||!visible(b.name,v)){world.push(null);continue;}
      let mat=parent||{T:[0,-drop,0],M:I,R:I};
      const w=wink&&wink[b.name];
      const track=w||tracks[b.name],t=w?(time%4.2):time;
      if(track||b.r.some(Boolean)){
        const pos=sample(track?.position,t,zero),rotation=sample(track?.rotation,t,zero),scale=sample(track?.scale,t,one);
        const R=rot(add(b.r,rotation)),M=R.map((v,k)=>v*scale[k%3]);
        const T=add(pos,sub(b.pivot,mv(M,b.pivot)));
        mat={M:mul(mat.M,M),R:mul(mat.R,R),T:add(mat.T,mv(mat.M,T))};
      }
      world.push(mat);
      if(b.size)send(mul(base,mat.M),mul(cam,mat.R),add(origin,mv(base,mat.T)),b.skin,b.first,b.size);
    }
    if(a.glassN&&v.shell!==false){
      gl.depthMask(false);send(base,cam,origin,2,a.glass,a.glassN);gl.depthMask(true);
    }
  }
  return function render(list){
    const {width:w,height:h}=canvas;
    gl.viewport(0,0,w,h);gl.clear(gl.COLOR_BUFFER_BIT|gl.DEPTH_BUFFER_BIT);
    gl.uniform2f(U.pixel,2/w,2/h);gl.disable(gl.DEPTH_TEST);
    for(const v of list){
      if(v.pitch<0||v.pitch>38||v.shadow===false)continue;
      const tall=v.id==='adult'||v.id==='strong',egg=v.id==='egg',r=(egg?9.3:tall?9.9:8.5)*v.size;
      send([r,0,0,0,.225*r,0,0,0,1],I,[v.x,v.y-(egg?10.6:tall?(v.ears?10.8:10):8)*v.size*Math.cos(rad*v.pitch),0],3,0,6);
    }
    gl.enable(gl.DEPTH_TEST);
    for(const v of list){gl.clear(gl.DEPTH_BUFFER_BIT);draw(v);}
  };
}
