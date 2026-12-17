const find = selector => document.querySelector(selector);
const featured = ['Pistachio','Seafoam','Glacier','Moonstone','Peony','Canyon','Sunflower'];
function scallops(radius, amplitude, count) {
  return Array.from({length:720}, (_,i) => {
    const a = Math.PI * i / 360;
    const r = radius + amplitude * Math.cos(count * a);
    return (i ? 'L' : 'M') + r*Math.sin(a) + ' ' + (-r*Math.cos(a));
  }).join('') + 'Z';
}
find('#bloom').setAttribute('d',scallops(.958,.041,12));
find('#rim').setAttribute('d',scallops(203,6,12));
for (let i=0; i<12; i++) {
  const dot = document.createElementNS('http://www.w3.org/2000/svg','circle');
  dot.setAttribute('cy',-188);
  dot.setAttribute('r',4);
  dot.setAttribute('transform','rotate('+i*30+')');
  find('#dots').append(dot);
}
const orbitColours = {
  Violet:'#B8A4FF', Lavender:'#C9B9FF', Sky:'#95CAFF', Mint:'#9BD8BE',
  Peach:'#FFB69F', Rose:'#F6B2CF', Lemon:'#EBD77F', Monochrome:'#E5E2E9',
  Lime:'#BAF655', Pear:'#DBE966', Aqua:'#66F4ED'
};
const orbitPalettes=Object.fromEntries(Object.entries(orbitColours).map(([key,c])=>[key,[c,c,'#82769d',c,c]]));
const featuredByFace = {
  petal:['Pistachio','Seafoam','Glacier','Moonstone','Peony','Canyon','Sunflower'],
  orbit:Object.keys(orbitColours).slice(0,7),
  meridian:['Canyon','Pistachio','Seafoam','Glacier','Moonstone','Peony','Sunflower']
};
function points(selector,count,r,render) {
  const group=find(selector);
  for(let i=0;i<count;i++){
    const a=i*Math.PI*2/count;
    const el=render(i,Math.round(r*Math.sin(a)),Math.round(-r*Math.cos(a)));
    group.insertAdjacentHTML('beforeend',el);
  }
}
points('#orbit .numbers',12,190,(i,x,y)=>
  '<text x="'+x+'" y="'+(y+8)+'" fill="'+(i%3?'#cdcbd5':'var(--light)')+'">'+String(i*5).padStart(2,'0')+'</text>');
points('#orbit .ticks',12,55,(i,x,y)=>'<circle cx="'+x+'" cy="'+y+'" r="'+(i%3?2:3)+'" fill="#15121f"/>');
points('#meridian .ticks',60,188,(i,x,y)=>'<circle cx="'+x+'" cy="'+y+'" r="'+(i%5?1:4)+'"/>');
find('#meridian .edge').setAttribute('d',scallops(204,0,1));

function setup(product){
  const get=selector=>product.querySelector(selector);
  const name=get('h2').textContent;
  const colours=product.id==='orbit'?orbitPalettes:palettes;
  const featured=featuredByFace[product.id];
  const quick=get('.quick');
  const modal=find('#palette');
  const choices=find('#choices');
  let selected;
  function swatch(key,full=false){
    const b=document.createElement('button');
    b.dataset.name=key;
    b.title=key;
    b.setAttribute('aria-label',key);
    b.setAttribute('aria-pressed',key===selected);
    b.style.setProperty('--chip',colours[key][1]);
    if(full) b.textContent=key;
    b.onclick=()=>{
      choose(key);
      if(full) modal.close();
    };
    return b;
  }
  function choose(key){
    selected=key;
    const [light,chip,rim,seconds,accent]=colours[key];
    for(const [prop,value] of Object.entries({light,chip,rim,seconds,accent}))
      product.style.setProperty('--'+prop,value);
    get('.selected').textContent=key;
    const list=featured.includes(key)?featured:[...featured.slice(0,-1),key];
    if(!quick.querySelector('[data-name="'+key+'"]')){
      quick.querySelectorAll('[data-name]').forEach(b=>b.remove());
      quick.prepend(...list.map(n=>swatch(n)));
    }
    quick.querySelectorAll('[data-name]').forEach(b=>b.setAttribute('aria-pressed',b.dataset.name===key));
  }
  choose(featured[0]);
  const applyFit=()=>{
    const inputs=get('.fit-settings').querySelectorAll('input');
    inputs.forEach(b=>get('.watch').classList.toggle(b.dataset.setting,b.checked));
    get('[data-setting=borderless]').disabled=!!get('[data-setting=expanded]')?.checked;
    if(product.id==='orbit'){
      get('.orbit-core').setAttribute('transform',get('[data-setting=expanded]').checked?'scale(1.18)':'scale(1)');
    }
  };
  get('.fit-settings').onchange=applyFit;
  applyFit();
  const modes=product.querySelectorAll('.modes button');
  modes.forEach((b,i)=>b.onclick=()=>{
    modes.forEach(option=>option.setAttribute('aria-pressed',option===b));
    get('.watch').classList.toggle('ambient',i===1);
  });
  get('.more').onclick=()=>{
    find('#paletteTitle').textContent=name+' colours';
    choices.replaceChildren(...Object.keys(colours).sort().map(n=>swatch(n,true)));
    modal.showModal();
    choices.querySelector('[aria-pressed=true]').scrollIntoView({block:'nearest'});
  };
  get('[data-open=install]').onclick=()=>{
    find('#forFace').textContent=name;
    find('#requirement').textContent=product.id==='orbit'?'Wear OS 4 or newer':'Wear OS 5 or newer';
    find('#chosen').textContent=selected;
    find('#install code').textContent='adb install -r '+get('.download').href.split('/').pop();
    find('#install').showModal();
  };
}
document.querySelectorAll('.product').forEach(setup);
document.querySelectorAll('dialog').forEach(d=>d.onclick=e=>{
  const r=d.getBoundingClientRect();
  if(e.target===d && (e.clientX<r.left || e.clientX>r.right || e.clientY<r.top || e.clientY>r.bottom)) d.close();
});
