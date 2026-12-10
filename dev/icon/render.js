(async function () {
    const fs = require('fs');
    const root = '/home/emppu/Projects/Minecraft Datapacks/mods/WhimsyDummy/dev/';
    const out = root + 'icon/frames/';
    const model = JSON.parse(fs.readFileSync(root + 'art/dummy.bbmodel', 'utf8'));
    for (const c of model.elements.filter(c => c.name.startsWith('straw_') && !c.name.includes('cuff'))) {
        const [x, y, z] = [0, 1, 2].map(i => (c.from[i] + c.to[i]) / 2);
        const y0 = c.from[1], h = c.to[1] - y0 + 1, u = 16 * (h - 1);
        Object.assign(c, {from: [x - 2.5, y0, z], to: [x + 2.5, y0 + h, z], uv_offset: [u, 64]});
        delete c.faces;
        const cross = Object.assign({}, c, {uuid: guid(), from: [x, y0, z - 2.5], to: [x, y0 + h, z + 2.5], uv_offset: [u, 59]});
        model.elements.push(cross);
        const add = nodes => nodes.forEach((n, i) => {
            if (n === c.uuid) nodes.splice(i + 1, 0, cross.uuid);
            else if (n.children) add(n.children);
        });
        add(model.outliner);
    }
    Codecs.project.load(model, {path: root + 'icon/scratch.bbmodel', name: 'scratch.bbmodel'});
    const mine = Project;
    Project.save_path = ''; Project.export_path = ''; Project.name = 'whimsy_icon';
    const tex = Texture.all[0];
    tex.fromDataURL('data:image/png;base64,' + fs.readFileSync(root + '../src/main/resources/assets/whimsy_dummy/textures/entity/dummy.png').toString('base64'));
    await new Promise(r => setTimeout(r, 800));
    Canvas.updateAll();
    const pv = Preview.selected;
    const hid = [];
    (Canvas.gizmos || []).concat((Canvas.scene.children || []).filter(c => c.name === 'grid_group' || c.isGridHelper))
        .forEach(g => { if (g.visible) { g.visible = false; hid.push(g); } });
    const size = [pv.width, pv.height];
    pv.loadAnglePreset(DefaultCameraPresets.find(p => p.id === 'north'));
    pv.resize(1000, 1000);
    const R = 400, CY = 20, a = 24 * Math.PI / 180, e = 10 * Math.PI / 180;
    pv.controls.target.set(0, CY, 0);
    pv.camOrtho.position.set(-Math.sin(a) * Math.cos(e) * R, CY + Math.sin(e) * R, -Math.cos(a) * Math.cos(e) * R);
    pv.camOrtho.up.set(0, 1, 0);
    pv.camOrtho.lookAt(0, CY, 0);
    pv.camOrtho.zoom = 0.42;
    pv.camOrtho.updateProjectionMatrix();
    const g = n => Group.all.find(x => x.name === n).mesh;
    const names = ['root', 'head', 'left_arm', 'right_arm', 'tuft'];
    const rest = {};
    names.forEach(n => { rest[n] = g(n).rotation.clone(); });
    const FPS = 60, LEN = 144, HIT = 24;
    const wave = (t, f, d) => t <= 0 ? 0 : Math.exp(-d * t) * Math.sin(2 * Math.PI * f * t) * Math.max(0, Math.min(1, (1.8 - t) / 0.4));
    for (let i = 0; i < LEN; i++) {
        const t = (i - HIT) / FPS;
        const set = (n, axis, deg) => { g(n).rotation[axis] = rest[n][axis] + deg * Math.PI / 180; };
        set('root', 'z', 34 * wave(t, 1.9, 2.6));
        set('head', 'z', 24 * wave(t - 0.06, 1.9, 2.6));
        set('left_arm', 'z', 30 * wave(t - 0.08, 2.4, 3));
        set('right_arm', 'z', 30 * wave(t - 0.08, 2.4, 3));
        set('tuft', 'z', 36 * wave(t - 0.1, 2.8, 3));
        Canvas.scene.updateMatrixWorld(true);
        pv.renderer.render(Canvas.scene, pv.camOrtho);
        fs.writeFileSync(out + 'f' + String(i).padStart(3, '0') + '.png', Buffer.from(pv.canvas.toDataURL('image/png').split(',')[1], 'base64'));
    }
    hid.forEach(x => { x.visible = true; });
    pv.resize(size[0], size[1]);
    mine.saved = true;
    await mine.close(true);
    return 'ok';
})();
