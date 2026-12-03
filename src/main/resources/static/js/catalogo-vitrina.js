document.addEventListener('DOMContentLoaded',()=>{
  const cards=[...document.querySelectorAll('.catalog-product')];
  const category=document.getElementById('filterCategory');
  const size=document.getElementById('filterSize');
  const color=document.getElementById('filterColor');
  const count=document.getElementById('catalogVisibleCount');
  const empty=document.getElementById('filterEmpty');
  const normalize=value=>(value||'').normalize('NFD').replace(/[\u0300-\u036f]/g,'').toLocaleLowerCase().trim();
  const update=()=>{
    let visible=0;
    cards.forEach(card=>{
      const variants=[...card.querySelectorAll('.catalog-size')];
      const matchCategory=!category?.value||normalize(card.dataset.category)===normalize(category.value);
      const matchSize=!size?.value||variants.some(v=>normalize(v.dataset.size)===normalize(size.value));
      const matchColor=!color?.value||variants.some(v=>normalize(v.dataset.color).includes(normalize(color.value)));
      const show=matchCategory&&matchSize&&matchColor;
      card.hidden=!show;
      if(show)visible++;
    });
    if(count)count.textContent=visible;
    if(empty)empty.hidden=visible!==0||cards.length===0;
  };
  [category,size,color].forEach(control=>control?.addEventListener('change',update));
  cards.forEach(card=>{
    const form=card.querySelector('.catalog-product__buy');
    const idInput=form?.querySelector('input[name="variante"]');
    const quantity=form?.querySelector('input[name="cantidad"]');
    const buy=form?.querySelector('button[type="submit"]');
    const label=buy?.querySelector('.catalog-buy-label');
    const chips=[...card.querySelectorAll('.catalog-size')];
    chips.forEach(chip=>{
      chip.disabled=false;
      chip.addEventListener('click',()=>{
      card.querySelectorAll('.catalog-size').forEach(other=>other.classList.toggle('is-selected',other===chip));
      if(idInput)idInput.value=chip.dataset.variantId;
      if(quantity){quantity.max='99';quantity.value='1';quantity.disabled=false;}
      if(buy)buy.disabled=false;
      if(label)label.textContent='Agregar al carrito';
    });
    });
    if(chips.length)chips[0].click();
  });

  const dock=document.getElementById('patriotaCartDock');
  if(dock){
    const toggle=document.getElementById('cartDockToggle');
    const panel=document.getElementById('cartMiniPanel');
    const close=document.getElementById('cartPanelClose');
    const continueShopping=document.getElementById('cartContinueShopping');
    const countBadge=document.getElementById('cartDockCount');
    const dockTotal=document.getElementById('cartDockTotal');
    const miniUnits=document.getElementById('cartMiniUnits');
    const miniTotal=document.getElementById('cartMiniTotal');
    const miniItems=document.getElementById('cartMiniItems');
    const target=document.getElementById('cartDockTarget');
    const toast=document.getElementById('cartAddToast');
    let toastTimer;
    const money=value=>`$ ${new Intl.NumberFormat('es-CO',{maximumFractionDigits:0}).format(Number(value)||0)}`;
    const celebrateArrival=()=>{
      target.classList.remove('is-catching');countBadge.classList.remove('is-counting');
      void target.offsetWidth;target.classList.add('is-catching');countBadge.classList.add('is-counting');
      window.setTimeout(()=>countBadge.classList.remove('is-counting'),520);
    };
    const setOpen=open=>{panel.hidden=!open;toggle.setAttribute('aria-expanded',String(open));if(open)panel.querySelector('.cart-mini-panel__close')?.focus({preventScroll:true});};
    toggle.addEventListener('click',()=>setOpen(panel.hidden));
    close.addEventListener('click',()=>{setOpen(false);toggle.focus({preventScroll:true});});
    continueShopping.addEventListener('click',()=>{setOpen(false);});
    document.addEventListener('keydown',event=>{if(event.key==='Escape'&&!panel.hidden)setOpen(false);});

    const flyToDock=(card,onArrival)=>{
      const source=card.querySelector('.catalog-product__photo img');
      if(!source||matchMedia('(prefers-reduced-motion: reduce)').matches){onArrival();celebrateArrival();return Promise.resolve();}
      const from=source.getBoundingClientRect(),to=target.getBoundingClientRect();
      const startX=from.left+from.width/2,startY=from.top+from.height/2;
      const dx=to.left+to.width/2-startX,dy=to.top+to.height/2-startY;
      const arc=Math.min(230,Math.max(125,Math.abs(dx)*.23));
      const point=t=>{
        const u=1-t,c1x=dx*.2,c1y=-arc,c2x=dx*.82,c2y=-arc*.72;
        return {x:3*u*u*t*c1x+3*u*t*t*c2x+t*t*t*dx,y:3*u*u*t*c1y+3*u*t*t*c2y+t*t*t*dy};
      };
      const frames=Array.from({length:25},(_,step)=>{
        const t=step/24,p=point(t),scale=1-.9*t;
        return {transform:`translate(${p.x}px,${p.y}px) scale(${scale}) rotate(${10*t}deg)`,opacity:1-.97*t,offset:t};
      });
      return new Promise(resolve=>{
        let completed=0;
        for(let index=0;index<5;index++){
          window.setTimeout(()=>{
            const flyer=source.cloneNode();
            const sizeFactor=1-index*.05,initialOpacity=1-index*.2;
            flyer.className='cart-flight';
            Object.assign(flyer.style,{position:'fixed',left:`${startX-43*sizeFactor}px`,top:`${startY-52*sizeFactor}px`,width:`${86*sizeFactor}px`,height:`${104*sizeFactor}px`,objectFit:'cover',zIndex:String(1200+index),pointerEvents:'none',borderRadius:'13px',boxShadow:'0 10px 32px #0008',transformOrigin:'center center',opacity:String(initialOpacity)});
            document.body.append(flyer);
            const delayedFrames=frames.map((frame,frameIndex)=>({...frame,opacity:frameIndex===0?initialOpacity:Math.min(initialOpacity,Number(frame.opacity)*initialOpacity)}));
            const animation=flyer.animate(delayedFrames,{duration:850,easing:'linear',fill:'forwards'});
            animation.onfinish=()=>{
              flyer.remove();
              if(index===0){
                onArrival();
                celebrateArrival();
              }
              completed++;if(completed===5)resolve();
            };
          },index*70);
        }
      });
    };

    const showToast=message=>{
      if(!toast)return;
      window.clearTimeout(toastTimer);toast.textContent=message;toast.classList.add('is-visible');
      toastTimer=window.setTimeout(()=>toast.classList.remove('is-visible'),2000);
    };

    const renderItems=items=>{
      miniItems.replaceChildren();
      items.forEach(item=>{
        const row=document.createElement('div');row.className='cart-mini-panel__item';
        if(item.imagen){const image=document.createElement('img');image.src=`/img/${encodeURIComponent(item.imagen)}`;image.alt='';row.append(image);}
        else{const mark=document.createElement('span');mark.className='cart-mini-panel__empty-mark';mark.textContent='PT';row.append(mark);}
        const info=document.createElement('div');info.className='cart-mini-panel__item-info';
        const name=document.createElement('strong');name.textContent=item.nombre;
        const spec=document.createElement('span');spec.textContent=`Talla ${item.talla} · ${item.color} · ${item.cantidad} ${item.cantidad===1?'unidad':'unidades'}`;
        const ref=document.createElement('small');ref.textContent=`REF. ${item.referencia}`;
        info.append(name,spec,ref);row.append(info);miniItems.append(row);
      });
    };

    document.querySelectorAll('form[data-cart-ajax="true"]').forEach(form=>form.addEventListener('submit',async event=>{
      event.preventDefault();
      const button=form.querySelector('button[type="submit"]');
      const card=form.closest('.catalog-product');
      const original=button?.innerHTML;
      if(button){button.disabled=true;button.classList.add('is-adding');}
      try{
        const response=await fetch(form.action,{method:'POST',body:new FormData(form),headers:{'X-Requested-With':'XMLHttpRequest','Accept':'application/json'},credentials:'same-origin'});
        if(response.redirected){location.assign(response.url);return;}
        const data=await response.json();
        if(!response.ok||!data.ok)throw new Error(data.mensaje||'No pudimos agregar esta prenda. Inténtalo de nuevo.');
        const chosenSize=card.querySelector('.catalog-size.is-selected')?.dataset.size||'';
        const message=`${card.querySelector('.catalog-product__title h2')?.textContent.trim()||'Prenda'} · ${chosenSize} agregada`;
        await flyToDock(card,()=>{
          countBadge.textContent=data.unidades;
          dockTotal.textContent=money(data.total);
          miniTotal.textContent=money(data.total);
          miniUnits.textContent=`${data.unidades} ${data.unidades===1?'prenda':'prendas'}`;
          renderItems(data.items);
          showToast(message);
        });
        form.querySelector('input[name="cantidad"]').value='1';
      }catch(error){
        const message=error instanceof SyntaxError?'Tu sesión pudo haber vencido. Vuelve a iniciar sesión para agregar prendas.':error.message;
        window.alert(message);
      }finally{
        if(button){button.disabled=false;button.classList.remove('is-adding');if(original)button.innerHTML=original;}
      }
    }));
  }
  update();
});
