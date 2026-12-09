// Builds hay_a/b/c in their own Blockbench tabs, saves hay_<v>.bbmodel, renders orthographic shots, closes the tabs.
(async function () {
    const fs = require('fs');
    const dir = '/home/emppu/Projects/Minecraft Datapacks/mods/WhimsyDummy/dev/art/';
    const shots = dir + 'out/shots/';
    fs.mkdirSync(shots, {recursive: true});
    const done = [];
    for (const v of ['a', 'b', 'c']) {
        const spec = JSON.parse(fs.readFileSync(dir + 'hay_' + v + '.json', 'utf8'));
        newProject(Formats.free);
        const mine = Project;
        Project.name = 'whimsy_hay_' + v;
        Project.box_uv = true;
        Project.texture_width = spec.texture[0];
        Project.texture_height = spec.texture[1];
        const t = new Texture({name: 'hay_' + v, uv_width: spec.texture[0], uv_height: spec.texture[1]});
        t.fromDataURL('data:image/png;base64,' + fs.readFileSync(dir + 'out/hay_' + v + '.png').toString('base64'));
        t.add(false);
        const root = new Group({name: 'root', origin: [0, 0, 0]});
        root.init();
        for (const c of spec.cubes) {
            const cube = new Cube({name: c.name, from: c.from, to: c.to, origin: c.origin || [0, 0, 0], rotation: c.rot || [0, 0, 0], box_uv: true, uv_offset: c.uv}).addTo(root).init();
            cube.applyTexture(t, true);
        }
        await new Promise(r => setTimeout(r, 600));
        mine.select();
        Canvas.updateAll();
        Blockbench.writeFile(dir + 'hay_' + v + '.bbmodel', {content: Codecs.project.compile()});
        const pv = Preview.selected;
        const hid = [];
        (Canvas.gizmos || []).concat((Canvas.scene.children || []).filter(c => c.name === 'grid_group' || c.isGridHelper))
            .forEach(g => { if (g.visible) { g.visible = false; hid.push(g); } });
        pv.loadAnglePreset(DefaultCameraPresets.find(p => p.id === 'north'));
        const R = 400, CY = 19;
        for (const [name, yaw, el] of [['front', 0, 0], ['three_quarter', 35, 16], ['back', 180, 0]]) {
            const a = yaw * Math.PI / 180, e = el * Math.PI / 180;
            pv.controls.target.set(0, CY, 0);
            pv.camOrtho.position.set(-Math.sin(a) * Math.cos(e) * R, CY + Math.sin(e) * R, -Math.cos(a) * Math.cos(e) * R);
            pv.camOrtho.up.set(0, 1, 0);
            pv.camOrtho.lookAt(0, CY, 0);
            pv.camOrtho.zoom = 0.55;
            pv.camOrtho.updateProjectionMatrix();
            pv.renderer.render(Canvas.scene, pv.camOrtho);
            fs.writeFileSync(shots + v + '_' + name + '.png', Buffer.from(pv.canvas.toDataURL('image/png').split(',')[1], 'base64'));
        }
        hid.forEach(g => { g.visible = true; });
        done.push([v, Cube.all.length]);
        mine.select();
        await mine.close(true);
    }
    return done;
})();
