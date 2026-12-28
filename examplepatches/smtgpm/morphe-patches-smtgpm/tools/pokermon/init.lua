local fs = love.filesystem
local cwd = ''
local function path(p)
    return (p:gsub('^' .. fs.getSaveDirectory() .. '/?', ''):gsub('/+', '/'):gsub('/$', ''))
end
local nfs = {
    getNormalizedPath = path,
    getWorkingDirectory = function() return cwd end,
    setWorkingDirectory = function(p) cwd = p return true end,
    newFileData = fs.newFileData
}
for _, key in ipairs{'getInfo','getDirectoryItems','read','write','append','remove','createDirectory','lines'} do
    nfs[key] = function(p, ...) return fs[key](path(p), ...) end
end
package.loaded['SMODS.nativefs'] = nfs
package.loaded.nativefs = nfs
local vars = {}
package.loaded.lovely = {
    mod_dir = 'Mods', version = '0.9.0-morphe',
    set_var = function(k,v) vars[k] = v end,
    remove_var = function(k) local v = vars[k] vars[k] = nil return v end,
    apply_patches = function(_, code) return code end,
    reload_patches = function() return false end
}
