//! The few OpenCL calls we need, loaded at run time so one build works with any driver.

use std::{cell::{Cell, RefCell}, env, ffi::{c_char, c_void, CStr, CString}, fs, hash::{DefaultHasher, Hash, Hasher}, mem::{size_of, size_of_val, transmute_copy}, ops::Range, path::Path, ptr, time::{Duration, Instant}};

type Handle = *mut c_void;

extern "C" {
    fn dlopen(path: *const c_char, flags: i32) -> Handle;
    fn dlsym(library: Handle, name: *const c_char) -> Handle;
}

const LIBRARIES: [&CStr; 2] = [c"/System/Library/Frameworks/OpenCL.framework/OpenCL", c"libOpenCL.so"];
const GPU: u64 = 4;
const READ_WRITE: u64 = 1;
const BUILD_LOG: u32 = 0x1183;
/// Values of the extension `cl_arm_import_memory`.
const IMPORT_TYPE: isize = 0x40B2;
const IMPORT_HOST: isize = 0x40B3;
const CACHE_LINE: usize = 64;
const MAP_READ_WRITE: u64 = 3;
const KEY: usize = 8;
const DRIVER_VERSION: u32 = 0x102D;
const BINARY_SIZES: u32 = 0x1165;
const BINARIES: u32 = 0x1166;
const OPTIONS: &CStr = c"-cl-std=CL1.2";

macro_rules! call {
    ($cl:expr, $name:literal ( $($value:expr => $kind:ty),* ) -> $result:ty) => {{
        let function: unsafe extern "C" fn($($kind),*) -> $result = transmute_copy(&$cl.symbol($name));
        function($($value),*)
    }};
}

pub struct Cl { library: Handle, device: Handle, context: Handle, queue: Handle, program: Handle, spare: RefCell<Vec<Buffer>>, allocated: Cell<usize>, importer: Handle, pub lending: bool, copying: Cell<Duration>, destination: Cell<Option<Buffer>>, lent: RefCell<Vec<Range<usize>>> }

/// `borrowed` buffers are the app's own memory and are not reused.
pub struct Buffer { handle: Handle, bytes: usize, borrowed: bool }

/// A kernel argument: a buffer, the bytes of a plain value, or the size in bytes of memory shared within a work group.
pub enum Arg<'a> { Buffer(&'a Buffer), Value(Vec<u8>), Local(usize) }

impl<'a> From<&'a Buffer> for Arg<'a> { fn from(buffer: &'a Buffer) -> Self { Arg::Buffer(buffer) } }
impl From<i32> for Arg<'_> { fn from(value: i32) -> Self { Arg::Value(value.to_ne_bytes().to_vec()) } }
impl From<f32> for Arg<'_> { fn from(value: f32) -> Self { Arg::Value(value.to_ne_bytes().to_vec()) } }
impl<const N: usize> From<[i32; N]> for Arg<'_> { fn from(value: [i32; N]) -> Self { Arg::Value(value.iter().flat_map(|v| v.to_ne_bytes()).collect()) } }
impl From<[f32; 4]> for Arg<'_> { fn from(value: [f32; 4]) -> Self { Arg::Value(value.iter().flat_map(|v| v.to_ne_bytes()).collect()) } }

impl Cl {
    /// Opens the GPU and compiles `source`, or loads it from the folder `TMPDIR` if it was compiled there before with the same driver.
    pub fn new(source: &str) -> Result<Self, String> {
        unsafe {
            let library = LIBRARIES.iter().map(|path| dlopen(path.as_ptr(), 2)).find(|library| !library.is_null()).ok_or("no OpenCL library")?;
            let mut cl = Cl { library, device: ptr::null_mut(), context: ptr::null_mut(), queue: ptr::null_mut(), program: ptr::null_mut(), spare: RefCell::default(), allocated: Cell::default(), importer: ptr::null_mut(), lending: true, copying: Cell::default(), destination: Cell::default(), lent: RefCell::default() };
            let (mut platform, mut error) = (ptr::null_mut(), 0);
            check("platform", call!(cl, c"clGetPlatformIDs"(1 => u32, &mut platform => *mut Handle, ptr::null_mut() => *mut u32) -> i32))?;
            check("device", call!(cl, c"clGetDeviceIDs"(platform => Handle, GPU => u64, 1 => u32, &mut cl.device => *mut Handle, ptr::null_mut() => *mut u32) -> i32))?;
            cl.context = call!(cl, c"clCreateContext"(ptr::null() => *const isize, 1 => u32, &cl.device => *const Handle, ptr::null_mut() => Handle, ptr::null_mut() => Handle, &mut error => *mut i32) -> Handle);
            check("context", error)?;
            cl.queue = call!(cl, c"clCreateCommandQueue"(cl.context => Handle, cl.device => Handle, 0 => u64, &mut error => *mut i32) -> Handle);
            check("queue", error)?;
            cl.importer = call!(cl, c"clGetExtensionFunctionAddressForPlatform"(platform => Handle, c"clImportMemoryARM".as_ptr() => *const c_char) -> Handle);
            let version = cl.driver_version();
            // Changes with the source, the driver and any damage to the stored program.
            let key = |binary: &[u8]| { let mut hasher = DefaultHasher::new(); (source, &version, binary).hash(&mut hasher); hasher.finish().to_ne_bytes() };
            let cache = env::var_os("TMPDIR").map(|folder| Path::new(&folder).join("gpusteps.program"));
            let compiled = cache.as_ref().and_then(|path| fs::read(path).ok()).filter(|bytes| bytes.len() > KEY && bytes[..KEY] == key(&bytes[KEY..]));
            if compiled.is_some_and(|bytes| cl.load(&bytes[KEY..])) { return Ok(cl) }
            cl.compile(source)?;
            if let Some(path) = cache {
                // Written under another name first, so that a half-written file is never read.
                let unfinished = path.with_extension("unfinished");
                let binary = cl.compiled();
                if fs::write(&unfinished, [&key(&binary)[..], &binary].concat()).is_ok() { let _ = fs::rename(unfinished, path); }
            }
            Ok(cl)
        }
    }

    unsafe fn driver_version(&self) -> Vec<u8> {
        let mut version = vec![0u8; 256];
        call!(self, c"clGetDeviceInfo"(self.device => Handle, DRIVER_VERSION => u32, version.len() => usize, version.as_mut_ptr() => *mut u8, ptr::null_mut() => *mut usize) -> i32);
        version
    }

    /// Takes a program from `compiled`. Returns false if the driver doesn't accept it.
    unsafe fn load(&mut self, binary: &[u8]) -> bool {
        let (mut status, mut error) = (0, 0);
        self.program = call!(self, c"clCreateProgramWithBinary"(self.context => Handle, 1 => u32, &self.device => *const Handle, &binary.len() => *const usize, &binary.as_ptr() => *const *const u8, &mut status => *mut i32, &mut error => *mut i32) -> Handle);
        status == 0 && error == 0 && self.build() == 0
    }

    unsafe fn build(&self) -> i32 {
        call!(self, c"clBuildProgram"(self.program => Handle, 1 => u32, &self.device => *const Handle, OPTIONS.as_ptr() => *const c_char, ptr::null_mut() => Handle, ptr::null_mut() => Handle) -> i32)
    }

    unsafe fn compile(&mut self, source: &str) -> Result<(), String> {
        let (text, mut error) = (CString::new(source).map_err(|e| e.to_string())?, 0);
        self.program = call!(self, c"clCreateProgramWithSource"(self.context => Handle, 1 => u32, &text.as_ptr() => *const *const c_char, ptr::null() => *const usize, &mut error => *mut i32) -> Handle);
        check("program", error)?;
        if self.build() == 0 { return Ok(()) }
        let mut log = vec![0u8; 1 << 16];
        call!(self, c"clGetProgramBuildInfo"(self.program => Handle, self.device => Handle, BUILD_LOG => u32, log.len() => usize, log.as_mut_ptr() => *mut u8, ptr::null_mut() => *mut usize) -> i32);
        Err(String::from_utf8_lossy(&log).trim_end_matches('\0').to_string())
    }

    /// The compiled program for this GPU and driver.
    unsafe fn compiled(&self) -> Vec<u8> {
        let mut size = 0usize;
        call!(self, c"clGetProgramInfo"(self.program => Handle, BINARY_SIZES => u32, size_of::<usize>() => usize, &mut size => *mut usize, ptr::null_mut() => *mut usize) -> i32);
        let mut binary = vec![0u8; size];
        call!(self, c"clGetProgramInfo"(self.program => Handle, BINARIES => u32, size_of::<Handle>() => usize, &binary.as_mut_ptr() => *const *mut u8, ptr::null_mut() => *mut usize) -> i32);
        binary
    }

    unsafe fn symbol(&self, name: &CStr) -> Handle {
        let symbol = dlsym(self.library, name.as_ptr());
        assert!(!symbol.is_null(), "missing {name:?}");
        symbol
    }

    /// Gives the GPU direct access to `data` if the driver allows it, otherwise a copy. `data` must stay unchanged until the buffer is released.
    pub fn lend<T: Copy>(&self, data: &[T]) -> Buffer {
        let begin = Instant::now();
        let buffer = self.import(data.as_ptr() as usize, size_of_val(data));
        self.copying.set(self.copying.get() + begin.elapsed());
        buffer.unwrap_or_else(|| self.upload(data))
    }

    fn import(&self, address: usize, bytes: usize) -> Option<Buffer> {
        // Android marks heap addresses in the top byte.
        let address = address & (usize::MAX >> 8);
        if !self.lending || self.importer.is_null() || address % CACHE_LINE != 0 { return None }
        let mut error = 0;
        let handle = unsafe {
            let import: unsafe extern "C" fn(Handle, u64, *const isize, usize, usize, *mut i32) -> Handle = transmute_copy(&self.importer);
            import(self.context, READ_WRITE, [IMPORT_TYPE, IMPORT_HOST, 0].as_ptr(), address, bytes, &mut error)
        };
        if error != 0 || handle.is_null() { return None }
        let buffer = Buffer { handle, bytes, borrowed: true };
        self.lent.borrow_mut().push(address..address + bytes);
        self.synchronise(&buffer);
        Some(buffer)
    }

    /// Makes borrowed memory look the same to the app and the GPU, whichever wrote to it last.
    fn synchronise(&self, buffer: &Buffer) {
        unsafe {
            let mut error = 0;
            let mapped = call!(self, c"clEnqueueMapBuffer"(self.queue => Handle, buffer.handle => Handle, 1 => u32, MAP_READ_WRITE => u64, 0 => usize, buffer.bytes => usize, 0 => u32, ptr::null() => *const Handle, ptr::null_mut() => *mut Handle, &mut error => *mut i32) -> Handle);
            assert_eq!(error, 0, "mapping");
            assert_eq!(call!(self, c"clEnqueueUnmapMemObject"(self.queue => Handle, buffer.handle => Handle, mapped => Handle, 0 => u32, ptr::null() => *const Handle, ptr::null_mut() => *mut Handle) -> i32), 0, "unmapping");
        }
    }

    /// Makes the next buffer of exactly this size use the memory of `data`, if the driver allows it, so that `download_into` has nothing to copy.
    /// Call it after lending the inputs: memory that overlaps them is copied as usual.
    pub fn write_into<T: Copy>(&self, data: &mut [T]) {
        let begin = Instant::now();
        let start = data.as_ptr() as usize & (usize::MAX >> 8);
        let end = start + size_of_val(data);
        let overlaps = self.lent.borrow().iter().any(|range| range.start < end && start < range.end);
        self.destination.set(if overlaps { None } else { self.import(start, size_of_val(data)) });
        self.copying.set(self.copying.get() + begin.elapsed());
    }

    /// Time spent on moving data to and from the GPU since the last call.
    pub fn copying(&self) -> Duration { self.copying.take() }

    pub fn upload<T: Copy>(&self, data: &[T]) -> Buffer {
        let begin = Instant::now();
        let buffer = self.empty::<T>(data.len());
        let result = unsafe { call!(self, c"clEnqueueWriteBuffer"(self.queue => Handle, buffer.handle => Handle, 1 => u32, 0 => usize, size_of_val(data) => usize, data.as_ptr().cast() => *const c_void, 0 => u32, ptr::null() => *const Handle, ptr::null_mut() => *mut Handle) -> i32) };
        assert_eq!(result, 0, "upload");
        self.copying.set(self.copying.get() + begin.elapsed());
        buffer
    }

    /// A buffer with undefined content, if possible a released one of up to twice the size: the first use of new memory is slow.
    pub fn empty<T>(&self, length: usize) -> Buffer {
        let bytes = length * size_of::<T>();
        match self.destination.take() {
            Some(buffer) if buffer.bytes == bytes => return buffer,
            other => self.destination.set(other),
        }
        let mut spare = self.spare.borrow_mut();
        let fitting = (0..spare.len()).filter(|&index| (bytes..=2 * bytes).contains(&spare[index].bytes)).min_by_key(|&index| spare[index].bytes);
        fitting.map_or_else(|| self.create(bytes), |index| spare.swap_remove(index))
    }

    fn create(&self, bytes: usize) -> Buffer {
        let mut error = 0;
        let handle = unsafe { call!(self, c"clCreateBuffer"(self.context => Handle, READ_WRITE => u64, bytes => usize, ptr::null_mut() => Handle, &mut error => *mut i32) -> Handle) };
        assert_eq!(error, 0, "buffer of {bytes} bytes");
        self.allocated.set(self.allocated.get() + bytes);
        Buffer { handle, bytes, borrowed: false }
    }

    pub fn download<T: Copy + Default>(&self, buffer: &Buffer, length: usize) -> Vec<T> {
        let mut data = vec![T::default(); length];
        self.download_into(buffer, &mut data);
        data
    }

    pub fn download_into<T: Copy>(&self, buffer: &Buffer, data: &mut [T]) {
        self.wait();
        self.lent.borrow_mut().clear();
        if let Some(unused) = self.destination.take() { self.release(unused) }
        let begin = Instant::now();
        if buffer.borrowed {
            self.synchronise(buffer);
            self.wait();
            return self.copying.set(self.copying.get() + begin.elapsed());
        }
        let result = unsafe { call!(self, c"clEnqueueReadBuffer"(self.queue => Handle, buffer.handle => Handle, 1 => u32, 0 => usize, size_of_val(data) => usize, data.as_mut_ptr().cast() => Handle, 0 => u32, ptr::null() => *const Handle, ptr::null_mut() => *mut Handle) -> i32) };
        assert_eq!(result, 0, "download");
        self.copying.set(self.copying.get() + begin.elapsed());
    }

    /// Runs a kernel over `columns` x `rows`, in work groups of size `group` if given. Does not wait for it to finish.
    pub fn run(&self, name: &str, columns: usize, rows: usize, group: Option<[usize; 2]>, arguments: &[Arg]) {
        unsafe {
            let (mut error, c_name) = (0, CString::new(name).unwrap());
            let kernel = call!(self, c"clCreateKernel"(self.program => Handle, c_name.as_ptr() => *const c_char, &mut error => *mut i32) -> Handle);
            assert_eq!(error, 0, "kernel {name}");
            for (index, argument) in arguments.iter().enumerate() {
                let (size, value): (usize, *const c_void) = match argument {
                    Arg::Buffer(buffer) => (size_of::<Handle>(), (&buffer.handle as *const Handle).cast()),
                    Arg::Local(bytes) => (*bytes, ptr::null()),
                    Arg::Value(bytes) => (bytes.len(), bytes.as_ptr().cast()),
                };
                assert_eq!(call!(self, c"clSetKernelArg"(kernel => Handle, index as u32 => u32, size => usize, value => *const c_void) -> i32), 0, "{name} argument {index}");
            }
            let result = call!(self, c"clEnqueueNDRangeKernel"(self.queue => Handle, kernel => Handle, 2 => u32, ptr::null() => *const usize, [columns, rows].as_ptr() => *const usize, group.as_ref().map_or(ptr::null(), |group| group.as_ptr()) => *const usize, 0 => u32, ptr::null() => *const Handle, ptr::null_mut() => *mut Handle) -> i32);
            assert_eq!(result, 0, "running {name}");
            call!(self, c"clReleaseKernel"(kernel => Handle) -> i32);
        }
    }

    /// Waits until everything started so far has finished.
    pub fn wait(&self) { assert_eq!(unsafe { call!(self, c"clFinish"(self.queue => Handle) -> i32) }, 0, "waiting") }

    /// Bytes of GPU memory held, in use or spare.
    pub fn allocated(&self) -> usize { self.allocated.get() }

    /// Hands a buffer back for reuse.
    pub fn release(&self, buffer: Buffer) {
        if !buffer.borrowed { return self.spare.borrow_mut().push(buffer) }
        self.wait();
        unsafe { call!(self, c"clReleaseMemObject"(buffer.handle => Handle) -> i32); }
    }
}

fn check(step: &str, code: i32) -> Result<(), String> { if code == 0 { Ok(()) } else { Err(format!("{step}: OpenCL error {code}")) } }
