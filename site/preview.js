const root = document.documentElement;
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
function swatch(name, full=false) {
  const button = document.createElement('button');
  button.dataset.name=name;
  button.title=name;
  button.setAttribute('aria-label',name);
  button.style.setProperty('--chip',palettes[name][1]);
  if(full) button.textContent=name;
  button.onclick=()=>{
    choose(name);
    if(full) find('#palette').close();
  };
  return button;
}
function choose(name) {
  const [light,chip,rim,seconds,accent]=palettes[name];
  for(const [key,value] of Object.entries({light,chip,rim,seconds,accent}))
    root.style.setProperty('--'+key,value);
  find('#selected').textContent=find('#chosen').textContent=name;
  const list=featured.includes(name) ? featured : [...featured.slice(0,-1),name];
  const quick=find('#quick');
  if(!quick.querySelector('[data-name="'+name+'"]')) {
    quick.querySelectorAll('[data-name]').forEach(b=>b.remove());
    quick.prepend(...list.map(n=>swatch(n)));
  }
  document.querySelectorAll('[data-name]').forEach(b=>b.setAttribute('aria-pressed',b.dataset.name===name));
}
Object.keys(palettes).sort().forEach(name=>find('#choices').append(swatch(name,true)));
choose(featured[0]);
const modes=document.querySelectorAll('.modes button');
modes.forEach((b,i)=>b.onclick=()=>{
  modes.forEach(option=>option.setAttribute('aria-pressed',option===b));
  find('.watch').classList.toggle('ambient',i===1);
});
document.querySelectorAll('[data-open]').forEach(b=>b.onclick=()=>{
  const modal=document.getElementById(b.dataset.open);
  modal.showModal();
  if(modal.id==='palette') modal.querySelector('[aria-pressed=true]').scrollIntoView({block:'nearest'});
});
document.querySelectorAll('dialog').forEach(d=>d.onclick=e=>{
  const r=d.getBoundingClientRect();
  if(e.target===d && (e.clientX<r.left || e.clientX>r.right || e.clientY<r.top || e.clientY>r.bottom)) d.close();
});
