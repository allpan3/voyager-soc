#----------------------------------------------------------------------------------------
# common gcc configuration/optimization
#----------------------------------------------------------------------------------------
SIM_OPT_CXXFLAGS := -O3
LRISCV=-lriscv

export USE_CHISEL6=1

# Voyager's verification collateral (VoyagerVerification) compiles the
# accelerator's gold model and testbench into the simulator. They need SystemC
# from Catapult and protobuf/abseil from the conda environment.
voyager_dir = $(base_dir)/generators/voyager

VOYAGER_SIM_CXXFLAGS = \
	-I$(voyager_dir) \
	-I$(voyager_dir)/test/common \
	-I$(voyager_dir)/src \
	-I$(voyager_dir)/test/compiler/proto \
	-I$(voyager_dir)/lib/xtensor/include \
	-I$(voyager_dir)/lib/xtl/include \
	-I$(voyager_dir)/lib/spdlog/include \
	-I$(CATAPULT_ROOT)/shared/include \
	-I$(CONDA_PREFIX)/include

VOYAGER_SIM_LDFLAGS = \
	-L$(CATAPULT_ROOT)/shared/lib \
	-Wl,-rpath,$(CATAPULT_ROOT)/shared/lib \
	-L$(CONDA_PREFIX)/lib \
	-Wl,-rpath,$(CONDA_PREFIX)/lib \
	-lsystemc \
	-lstdc++fs \
	-labsl_hash \
	-labsl_log_internal_message \
	-labsl_log_internal_check_op \
	-labsl_log_internal_nullguard \
	-lprotobuf

SIM_CXXFLAGS = \
	$(CXXFLAGS) \
	$(SIM_OPT_CXXFLAGS) \
	-std=c++17 \
	-I$(RISCV)/include \
	-I$(dramsim_dir) \
	-I$(GEN_COLLATERAL_DIR) \
	$(VOYAGER_SIM_CXXFLAGS) \
	$(EXTRA_SIM_CXXFLAGS)

SIM_LDFLAGS = \
	$(LDFLAGS) \
	-L$(RISCV)/lib \
	-Wl,-rpath,$(RISCV)/lib \
	-L$(sim_dir) \
	-L$(dramsim_dir) \
	$(LRISCV) \
	-lfesvr \
	-ldramsim \
	$(VOYAGER_SIM_LDFLAGS) \
	$(EXTRA_SIM_LDFLAGS)

CLOCK_PERIOD ?= 1.0
RESET_DELAY ?= 777.7

SIM_PREPROC_DEFINES = \
	+define+CLOCK_PERIOD=$(CLOCK_PERIOD) \
	+define+RESET_DELAY=$(RESET_DELAY) \
	+define+PRINTF_COND=$(TB).printf_cond \
	+define+STOP_COND=!$(TB).reset \
	+define+MODEL=$(MODEL) \
	+define+RANDOMIZE_MEM_INIT \
	+define+RANDOMIZE_REG_INIT \
	+define+RANDOMIZE_GARBAGE_ASSIGN \
	+define+RANDOMIZE_INVALID_ASSIGN \
	$(EXTRA_SIM_PREPROC_DEFINES)
